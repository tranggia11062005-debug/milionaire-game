import { useEffect, useRef, useState } from "react";
import { api, message } from "../lib/api.js";
import { useLoad } from "../lib/useLoad.js";

const IN_PROGRESS = "IN_PROGRESS";

async function request(method, path, config) {
  const { data } = await api.request({ method, url: path, ...config });
  return data.data;
}

async function loadGame(path, signal) {
  const session = await request("get", path, { signal });
  const question = session.status === IN_PROGRESS && !session.answered
    ? await request("get", path + "/current-question", { signal })
    : null;
  return { session, question, feedback: null };
}

export default function useGameSession(id) {
  const path = "/game-sessions/" + id;
  const lifelineList = useLoad(path + "/lifelines");
  const [recentLifelines, setRecentLifelines] = useState({});
  const lifelines = {
    ...Object.fromEntries((lifelineList.data?.data ?? []).map((entry) => [entry.type, entry])),
    ...recentLifelines,
  };
  const [game, setGame] = useState(null);
  const [selected, setSelected] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [retryCount, setRetryCount] = useState(0);
  const [now, setNow] = useState(Date.now);
  const pending = useRef(false);
  const session = game?.session;
  const deadline = session?.status === IN_PROGRESS && !session.answered
    ? Date.parse(session.questionStartedAt) + session.questionSeconds * 1000
    : null;
  const remaining = deadline == null
    ? null
    : Math.max(0, Math.ceil((deadline - now) / 1000));

  useEffect(() => {
    const controller = new AbortController();
    loadGame(path, controller.signal)
      .then((loaded) => {
        if (controller.signal.aborted) return;
        setGame(loaded);
        setNow(Date.now());
      })
      .catch((error) => {
        if (!controller.signal.aborted) setError(message(error));
      });
    return () => controller.abort();
  }, [path, retryCount]);

  useEffect(() => {
    if (deadline == null) return;
    const tick = setInterval(() => setNow(Date.now()), 250);
    return () => clearInterval(tick);
  }, [deadline]);

  useEffect(() => {
    if (remaining !== 0 || busy) return;
    const controller = new AbortController();
    let timer = setTimeout(async function verifyDeadline() {
      try {
        const refreshed = await loadGame(path, controller.signal);
        if (controller.signal.aborted) return;
        if (
          refreshed.session.status !== IN_PROGRESS ||
          refreshed.session.answered ||
          Date.parse(refreshed.session.questionStartedAt) +
            refreshed.session.questionSeconds * 1000 !== deadline
        ) {
          setGame(refreshed);
          setSelected(null);
          setNow(Date.now());
          setError("");
          return;
        }
      } catch (error) {
        if (controller.signal.aborted) return;
        setError(message(error));
      }
      timer = setTimeout(verifyDeadline, 1000);
    }, 0);
    return () => {
      controller.abort();
      clearTimeout(timer);
    };
  }, [remaining, busy, path, deadline]);

  async function mutate(action) {
    if (pending.current) return;
    pending.current = true;
    setBusy(true);
    setError("");
    try {
      setGame(await action());
      setNow(Date.now());
    } catch (error) {
      setError(message(error));
      if (error.response?.status === 409 || !error.response) {
        lifelineList.reload();
        try {
          setGame(await loadGame(path));
          setSelected(null);
          setNow(Date.now());
        } catch {
          // Keep the last known question available when synchronization fails.
        }
      }
    } finally {
      pending.current = false;
      setBusy(false);
    }
  }

  function submit() {
    if (!selected || !game.question || session.answered || remaining === 0) return;
    return mutate(async () => {
      const feedback = await request("post", path + "/submit-answer", {
        data: { questionId: game.question.questionId, answerId: selected },
      });
      return { ...game, session: feedback.session, feedback };
    });
  }

  function next() {
    return mutate(async () => {
      await request("post", path + "/next-question");
      const loaded = await loadGame(path);
      setSelected(null);
      return loaded;
    });
  }

  function stop() {
    return mutate(async () => {
      const session = await request("post", path + "/stop");
      return { ...game, session };
    });
  }

  function useLifeline(type, endpoint) {
    if (!game?.question || session.answered || remaining === 0 || !lifelines[type] || lifelines[type].used) return;
    return mutate(async () => {
      const used = await request("post", path + "/lifelines/" + endpoint);
      setRecentLifelines((previous) => ({ ...previous, [used.type]: used }));

      const eliminated = used.result?.eliminatedAnswerIds;
      if (!eliminated?.length) return game;

      setSelected((previous) => (eliminated.includes(previous) ? null : previous));
      return {
        ...game,
        question: {
          ...game.question,
          answers: game.question.answers.filter(({ answerId }) => !eliminated.includes(answerId)),
        },
      };
    });
  }

  function retry() {
    setError("");
    setRetryCount((count) => count + 1);
  }

  return {
    game,
    selected,
    setSelected,
    error,
    busy,
    remaining,
    retry,
    submit,
    next,
    stop,
    lifelines,
    lifelineList,
    useLifeline,
  };
}
