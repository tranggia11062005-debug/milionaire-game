import { prizes } from "../data/gameGuide.js";
import { useLoad } from "../lib/useLoad.js";

const defaultLadder = prizes.map((money, index) => ({ level: index + 1, money }));

export function usePrizeLadder() {
  const { data } = useLoad("/prizes");
  return data?.data?.length === defaultLadder.length ? data.data : defaultLadder;
}
