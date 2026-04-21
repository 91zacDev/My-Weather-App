const form = document.getElementById('form');
const cityInput = document.getElementById('city');
const btn = document.getElementById('btn');
const statusEl = document.getElementById('status');

const resultEl = document.getElementById('result');
const errorEl = document.getElementById('error');

const placeEl = document.getElementById('place');
const coordsEl = document.getElementById('coords');
const tempEl = document.getElementById('temp');
const timeEl = document.getElementById('time');
const windEl = document.getElementById('wind');
const codeEl = document.getElementById('code');

function setLoading(isLoading) {
  btn.disabled = isLoading;
  statusEl.textContent = isLoading ? 'Buscando…' : '';
}

function showError(message) {
  errorEl.style.display = 'block';
  errorEl.textContent = message;
  resultEl.style.display = 'none';
}

function showResult(data) {
  errorEl.style.display = 'none';
  resultEl.style.display = 'block';

  placeEl.textContent = data.city;
  coordsEl.textContent = `lat ${Number(data.latitude).toFixed(4)}, lon ${Number(data.longitude).toFixed(4)}`;
  tempEl.textContent = `${Number(data.temperatureC).toFixed(1)} °C`;

  timeEl.textContent = data.time ? `hora: ${data.time}` : 'hora: —';
  windEl.textContent = (typeof data.windSpeedKmh === 'number') ? `vento: ${data.windSpeedKmh.toFixed(1)} km/h` : 'vento: —';
}

async function fetchTemperature(city) {
  const url = `/api/temperature?city=${encodeURIComponent(city)}`;
  const res = await fetch(url, { headers: { 'Accept': 'application/json' } });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || `Erro HTTP ${res.status}`);
  }
  return data;
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const city = cityInput.value.trim();
  if (!city) return;

  try {
    setLoading(true);
    const data = await fetchTemperature(city);
    showResult(data);
  } catch (err) {
    showError(err?.message ?? String(err));
  } finally {
    setLoading(false);
  }
});

// Convenience: allow pasting city and pressing Enter
cityInput.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') {
    // submit will be handled by form
  }
});
