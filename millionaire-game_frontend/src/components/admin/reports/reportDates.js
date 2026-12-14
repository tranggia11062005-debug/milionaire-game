export function reportDates({ from, to }) {
  return {
    ...(from && { from: new Date(from + "T00:00:00").toISOString() }),
    ...(to && { to: new Date(to + "T23:59:59.999").toISOString() }),
  };
}
