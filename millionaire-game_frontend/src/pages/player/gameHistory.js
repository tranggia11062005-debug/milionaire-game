const outcomes = {
  IN_PROGRESS: "Đang chơi",
  WIN: "Chiến thắng",
  LOSE: "Thua",
  STOP: "Đã dừng",
};

export function outcomeLabel(status) {
  return outcomes[status] ?? "Đã kết thúc";
}

export async function summarizeHistory(firstPage, loadPage) {
  let highestPrize = 0;
  let mostCorrect = 0;
  let page = firstPage;

  for (let index = 0; index < firstPage.totalPages; index++) {
    if (index > 0) page = await loadPage(index);
    for (const session of page.content) {
      mostCorrect = Math.max(mostCorrect, session.correctCount);
      if (session.status !== "IN_PROGRESS") {
        highestPrize = Math.max(highestPrize, session.totalMoney);
      }
    }
  }

  return { highestPrize, mostCorrect };
}
