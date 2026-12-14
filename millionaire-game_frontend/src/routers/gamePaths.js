export function isGameSessionId(id) {
  return /^[1-9]\d*$/.test(id ?? "");
}

export function isPlayerReturnPath(path) {
  if (path === "/lobby" || path === "/history") return true;
  const match = /^\/(?:play|result|history)\/([^/]+)$/.exec(path ?? "");
  return isGameSessionId(match?.[1]);
}
