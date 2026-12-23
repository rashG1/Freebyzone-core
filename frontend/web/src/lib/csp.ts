export function contentSecurityPolicy(nonce: string, development: boolean) {
  const scripts = `script-src 'self' 'nonce-${nonce}' 'strict-dynamic'`;
  const styles = "style-src 'self'";
  return [
    "default-src 'self'",
    development ? `${scripts} 'unsafe-eval'` : scripts,
    development ? `${styles} 'unsafe-inline'` : `${styles} 'nonce-${nonce}'`,
    "img-src 'self' data: blob:",
    "font-src 'self'",
    "connect-src 'self'",
    "object-src 'none'",
    "base-uri 'none'",
    "form-action 'self'",
    "frame-ancestors 'none'",
  ].join("; ");
}
