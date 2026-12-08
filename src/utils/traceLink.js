const LOCAL_ORIGIN_PATTERN = /^(https?:\/\/)(localhost|127\.0\.0\.1)/

function readLanIp() {
  const meta = document.querySelector('meta[name="lan-ip"]')
  return meta?.content?.trim() || ''
}

/**
 * 生成消费者溯源详情页的可扫码地址。
 * 本机以 localhost 调试时替换为局域网 IP（由 Vite 注入 meta），手机与电脑处于同一网络即可扫码打开。
 */
export function buildTraceDetailUrl(code) {
  const origin = window.location.origin
  const lanIp = readLanIp()
  const base =
    lanIp && LOCAL_ORIGIN_PATTERN.test(origin)
      ? origin.replace(LOCAL_ORIGIN_PATTERN, `$1${lanIp}`)
      : origin
  return `${base}/h5/trace/detail?code=${encodeURIComponent(code)}`
}
