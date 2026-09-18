(() => {
  const cfg = window.DEXTER_BOT_CONFIG || {};
  const repo = cfg.repository || "Black7i77/Dexter-Bot";
  const apk = cfg.apkAsset || "Dexter-Bot.apk";
  const base = `https://github.com/${repo}`;
  const links = {
    source: base,
    releases: `${base}/releases`,
    apk: `${base}/releases/latest/download/${encodeURIComponent(apk)}`
  };
  document.querySelectorAll('[data-source-link]').forEach(a => a.href = links.source);
  document.querySelectorAll('[data-releases-link]').forEach(a => a.href = links.releases);
  document.querySelectorAll('[data-apk-link]').forEach(a => a.href = links.apk);
})();
