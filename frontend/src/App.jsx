import { useEffect, useState } from 'react';

const money = n => Number(n).toLocaleString('en-IN', { style: 'currency', currency: 'INR' });

async function api(path, options) {
  const res = await fetch('/api' + path, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || 'Cannot reach the server. Is the backend running?');
  return data;
}

export default function App() {
  const [accounts, setAccounts] = useState([]);
  const [selected, setSelected] = useState(null);
  const [history, setHistory] = useState([]);
  const [toId, setToId] = useState('');
  const [amount, setAmount] = useState('');
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);

  const show = e => setMessage(e.message);
  const loadAccounts = () => api('/accounts').then(list => {
    setAccounts(list);
    setSelected(s => s ?? list[0]?.id);
  });

  useEffect(() => { loadAccounts().catch(show); }, []);
  useEffect(() => {
    if (!selected) return;
    let current = true;
    api(`/accounts/${selected}/transactions`).then(h => current && setHistory(h)).catch(show);
    return () => { current = false; };
  }, [selected, accounts]);

  const name = id => accounts.find(a => a.id === id)?.holder;

  async function send(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await api('/transfers', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ fromId: selected, toId: Number(toId), amount }),
      });
      setAmount('');
      setMessage('Money sent');
      await loadAccounts();
    } catch (err) {
      show(err);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main>
      <h1>Money transfer</h1>
      <div className="accounts">
        {accounts.map(a => (
          <button key={a.id} aria-pressed={a.id === selected}
            onClick={() => { setSelected(a.id); setToId(''); setMessage(''); }}>
            <span>{a.holder}</span><strong>{money(a.balance)}</strong>
          </button>
        ))}
      </div>

      <h2>Send from {name(selected)}</h2>
      <form onSubmit={send}>
        <select value={toId} onChange={e => setToId(e.target.value)} required aria-label="To account">
          <option value="">Send to…</option>
          {accounts.filter(a => a.id !== selected).map(a => <option key={a.id} value={a.id}>{a.holder}</option>)}
        </select>
        <input type="number" min="0.01" step="0.01" value={amount} required
          onChange={e => setAmount(e.target.value)} placeholder="Amount" aria-label="Amount" />
        <button disabled={busy}>{busy ? 'Sending…' : 'Send money'}</button>
      </form>
      <p role="status">{message}</p>

      <h2>Transactions</h2>
      {history.length === 0 && <p>No transactions yet. Send money to see it here.</p>}
      <ul>
        {history.map(t => {
          const out = t.fromId === selected;
          return (
            <li key={t.id}>
              <span>{out ? `To ${name(t.toId)}` : `From ${name(t.fromId)}`}<small>{new Date(t.createdAt).toLocaleString()}</small></span>
              <strong className={out ? 'out' : 'in'}>{out ? '−' : '+'}{money(t.amount)}</strong>
            </li>
          );
        })}
      </ul>
    </main>
  );
}
