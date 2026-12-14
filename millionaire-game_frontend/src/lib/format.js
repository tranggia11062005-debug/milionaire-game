const numberFormat = new Intl.NumberFormat("vi-VN");

export function formatMoney(value) {
  return numberFormat.format(value) + " đ";
}
