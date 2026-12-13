async function loadStatus() {
  const badge = document.getElementById('health');
  try {
    const h = await (await fetch('/health')).json();
    badge.textContent = h.status;
    badge.className = 'badge ' + (h.status === 'UP' ? 'up' : 'down');

    const info = await (await fetch('/api/info')).json();
    document.getElementById('version').textContent = info.version;
  } catch (e) {
    badge.textContent = 'DOWN';
    badge.className = 'badge down';
  }
}

async function calculate() {
  const a = document.getElementById('a').value;
  const b = document.getElementById('b').value;
  const op = document.getElementById('op').value;
  const out = document.getElementById('result');
  const box = out.parentElement;

  try {
    const res = await fetch(`/api/calc?op=${op}&a=${a}&b=${b}`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Error');
    out.textContent = data.result;
    box.classList.remove('error');
  } catch (e) {
    out.textContent = e.message;
    box.classList.add('error');
  }
}

document.getElementById('calc').addEventListener('click', calculate);
loadStatus();