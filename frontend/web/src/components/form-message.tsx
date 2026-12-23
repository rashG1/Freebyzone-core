export function FormMessage({ text }: { text?: string }) {
  return (
    <div role="alert">{text && <p className="rounded-md bg-tint p-3 font-semibold text-lotus-dark">{text}</p>}</div>
  );
}
