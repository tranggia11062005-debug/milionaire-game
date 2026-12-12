const outcomes = {
  IN_PROGRESS: "Đang chơi",
  WIN: "Chiến thắng",
  LOSE: "Thua",
  STOP: "Đã dừng",
};

export function outcomeLabel(status) {
  return outcomes[status] ?? "Đã kết thúc";
}
