export default function Resource({ result, children }) {
  if (result.loading) return <p role="status">Loading…</p>;
  if (result.error) return <p role="alert">{result.error}</p>;
  return children(result.data);
}
