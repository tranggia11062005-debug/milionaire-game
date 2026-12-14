import Field from "../../common/Field.jsx";

export default function ReportDates({ from, to, onChange }) {
  return (
    <>
      <Field
        label="Từ ngày"
        type="date"
        value={from}
        min="0001-01-01"
        max={to || undefined}
        onChange={(event) => {
          if (event.target.validity.valid && event.target.value.length <= 10) onChange("from", event.target.value);
        }}
      />
      <Field
        label="Đến ngày"
        type="date"
        value={to}
        min={from || "0001-01-01"}
        max="9999-12-31"
        onChange={(event) => {
          if (event.target.validity.valid) onChange("to", event.target.value);
        }}
      />
    </>
  );
}
