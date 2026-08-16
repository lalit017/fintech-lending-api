import { useEffect, useState, useCallback } from "react";
import { api } from "../api/client";
import { Card, StatusBadge, Money, Button, ErrorBanner } from "./ui";
import { Plus, ArrowRight, Inbox } from "lucide-react";

export default function Dashboard({ onSelectLoan, onNewApplication }) {
  const [loans, setLoans] = useState(null);
  const [error, setError] = useState(null);

  const load = useCallback(() => {
    setError(null);
    api
      .getMyLoans()
      .then(setLoans)
      .catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  return (
    <div>
      <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="max-w-xl font-display text-3xl font-medium leading-tight text-ink">My loans</p>
          <p className="mt-2 max-w-lg text-sm text-muted">
            Everything you've applied for, in one place — no IDs to remember.
          </p>
        </div>
        <Button onClick={onNewApplication}>
          <Plus size={16} />
          New application
        </Button>
      </div>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      {loans === null && !error && <p className="text-sm text-muted">Loading your loans…</p>}

      {loans && loans.length === 0 && (
        <Card className="flex flex-col items-center py-16 text-center">
          <Inbox className="mb-3 text-muted" size={28} />
          <p className="text-ink">You haven't applied for a loan yet.</p>
          <p className="mt-1 text-sm text-muted">Submit your first application to see it here.</p>
          <Button className="mt-5" onClick={onNewApplication}>
            <Plus size={16} />
            New application
          </Button>
        </Card>
      )}

      {loans && loans.length > 0 && (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {loans.map((loan) => (
            <button key={loan.id} onClick={() => onSelectLoan(loan.id)} className="text-left">
              <Card className="h-full transition hover:border-gold/40">
                <div className="mb-3 flex items-start justify-between">
                  <span className="text-xs uppercase tracking-wide text-muted">Loan #{loan.id}</span>
                  <StatusBadge status={loan.status} />
                </div>
                <div className="font-display text-lg text-ink">{loan.purpose}</div>
                <dl className="mt-3 space-y-1.5 text-sm">
                  <div className="flex justify-between">
                    <dt className="text-muted">Amount</dt>
                    <dd className="text-ink">
                      <Money value={loan.loanAmount} />
                    </dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-muted">Tenure</dt>
                    <dd className="font-mono text-ink">{loan.tenureMonths} mo</dd>
                  </div>
                </dl>
                <div className="mt-4 flex items-center gap-1 text-xs font-medium text-gold">
                  Open workspace
                  <ArrowRight size={13} />
                </div>
              </Card>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
