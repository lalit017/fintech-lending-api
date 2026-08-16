import { useState, useEffect } from "react";
import { api } from "../api/client";
import { Card, SectionLabel, Field, Input, Button, ErrorBanner, StatusBadge, Money } from "./ui";
import RiskGauge from "./RiskGauge";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";
import { Zap, Wallet, ReceiptText, ArrowLeft } from "lucide-react";

export default function WorkspacePanel({ loanId, onBack }) {
  const [loan, setLoan] = useState(null);
  const [decision, setDecision] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [repaymentAmount, setRepaymentAmount] = useState("");
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(null); // which action is in flight

  useEffect(() => {
    if (loanId) loadLoan(loanId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [loanId]);

  async function loadLoan(id) {
    setError(null);
    setBusy("load");
    try {
      const loanData = await api.getLoan(id);
      setLoan(loanData);
      try {
        const decisionData = await api.getDecision(id);
        setDecision(decisionData);
      } catch {
        setDecision(null);
      }
      try {
        const txns = await api.getTransactions(id);
        setTransactions(txns);
      } catch {
        setTransactions([]);
      }
    } catch (err) {
      setError(err.message);
      setLoan(null);
      setDecision(null);
    } finally {
      setBusy(null);
    }
  }

  async function handleEvaluate() {
    setError(null);
    setBusy("decision");
    try {
      const result = await api.evaluateLoan(loan.id);
      setDecision(result);
      const refreshed = await api.getLoan(loan.id);
      setLoan(refreshed);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(null);
    }
  }

  async function handleDisburse() {
    setError(null);
    setBusy("disburse");
    try {
      await api.disburseLoan(loan.id);
      const refreshed = await api.getLoan(loan.id);
      setLoan(refreshed);
      const txns = await api.getTransactions(loan.id);
      setTransactions(txns);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(null);
    }
  }

  async function handleRepay(e) {
    e.preventDefault();
    setError(null);
    setBusy("repay");
    try {
      await api.recordRepayment(loan.id, { amount: Number(repaymentAmount) });
      setRepaymentAmount("");
      const txns = await api.getTransactions(loan.id);
      setTransactions(txns);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(null);
    }
  }

  const chartData = loan
    ? [
        { name: "Requested", amount: Number(loan.loanAmount) },
        { name: "Approved", amount: decision?.approvedAmount ? Number(decision.approvedAmount) : 0 },
      ]
    : [];

  return (
    <div className="space-y-6">
      <button onClick={onBack} className="flex items-center gap-1.5 text-sm text-muted hover:text-ink">
        <ArrowLeft size={14} />
        Back to my loans
      </button>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      {busy === "load" && !loan && <p className="text-sm text-muted">Loading loan…</p>}

      {loan && (
        <div className="grid gap-6 lg:grid-cols-5">
          <Card className="lg:col-span-2 flex flex-col items-center">
            <div className="mb-4 flex w-full items-center justify-between">
              <span className="text-xs uppercase tracking-wide text-muted">Loan #{loan.id}</span>
              <StatusBadge status={loan.status} />
            </div>
            <RiskGauge score={decision?.riskScore} />
            {decision?.remarks && (
              <p className="mt-2 text-center text-xs text-muted">{decision.remarks}</p>
            )}
          </Card>

          <Card className="lg:col-span-3">
            <div className="mb-4 flex items-center justify-between">
              <div>
                <div className="font-display text-lg text-ink">{loan.applicantName}</div>
                <div className="text-sm text-muted">{loan.purpose}</div>
              </div>
            </div>

            <dl className="grid grid-cols-2 gap-4 text-sm sm:grid-cols-3">
              <div>
                <dt className="text-xs uppercase tracking-wide text-muted">Requested</dt>
                <dd className="mt-0.5 text-ink"><Money value={loan.loanAmount} /></dd>
              </div>
              <div>
                <dt className="text-xs uppercase tracking-wide text-muted">Tenure</dt>
                <dd className="mt-0.5 font-mono text-ink">{loan.tenureMonths} mo</dd>
              </div>
              <div>
                <dt className="text-xs uppercase tracking-wide text-muted">Base rate</dt>
                <dd className="mt-0.5 font-mono text-ink">{loan.interestRate}%</dd>
              </div>
              {decision && (
                <>
                  <div>
                    <dt className="text-xs uppercase tracking-wide text-muted">Approved amount</dt>
                    <dd className="mt-0.5 text-approved"><Money value={decision.approvedAmount} /></dd>
                  </div>
                  <div>
                    <dt className="text-xs uppercase tracking-wide text-muted">Approved rate</dt>
                    <dd className="mt-0.5 font-mono text-approved">
                      {decision.approvedInterestRate ? `${decision.approvedInterestRate}%` : "—"}
                    </dd>
                  </div>
                  <div>
                    <dt className="text-xs uppercase tracking-wide text-muted">Decision</dt>
                    <dd className="mt-0.5 text-ink">{decision.decisionType?.replace("_", " ")}</dd>
                  </div>
                </>
              )}
            </dl>

            {decision?.approvedAmount && (
              <div className="mt-6 h-32">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={chartData} layout="vertical" margin={{ left: 0, right: 16 }}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#26314A" horizontal={false} />
                    <XAxis type="number" hide />
                    <YAxis type="category" dataKey="name" width={80} tick={{ fill: "#8793AD", fontSize: 12 }} axisLine={false} tickLine={false} />
                    <Tooltip
                      contentStyle={{ background: "#131B2C", border: "1px solid #26314A", borderRadius: 8, fontSize: 12 }}
                      formatter={(v) => [`₹${Number(v).toLocaleString("en-IN")}`, "Amount"]}
                    />
                    <Bar dataKey="amount" fill="#D4A24C" radius={[0, 6, 6, 0]} barSize={22} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            )}

            <div className="mt-6 flex flex-wrap gap-3">
              <Button onClick={handleEvaluate} disabled={busy === "decision" || !["PENDING", "UNDER_REVIEW"].includes(loan.status)}>
                <Zap size={16} />
                {busy === "decision" ? "Evaluating…" : "Run credit decision"}
              </Button>
              <Button variant="ghost" onClick={handleDisburse} disabled={busy === "disburse" || loan.status !== "APPROVED"}>
                <Wallet size={16} />
                {busy === "disburse" ? "Disbursing…" : "Disburse loan"}
              </Button>
            </div>
          </Card>

          {loan.status === "DISBURSED" && (
            <Card className="lg:col-span-2">
              <SectionLabel eyebrow="Repayment" title="Record an instalment" />
              <form onSubmit={handleRepay} className="flex items-end gap-3">
                <div className="flex-1">
                  <Field label="Amount (₹)">
                    <Input type="number" min="0.01" step="0.01" value={repaymentAmount} onChange={(e) => setRepaymentAmount(e.target.value)} placeholder="9500" required />
                  </Field>
                </div>
                <Button type="submit" disabled={busy === "repay"}>
                  {busy === "repay" ? "Recording…" : "Record"}
                </Button>
              </form>
            </Card>
          )}

          <Card className={loan.status === "DISBURSED" ? "lg:col-span-3" : "lg:col-span-5"}>
            <div className="mb-4 flex items-center gap-2">
              <ReceiptText size={16} className="text-gold" />
              <span className="font-display text-lg text-ink">Transaction ledger</span>
            </div>
            {transactions.length === 0 ? (
              <p className="text-sm text-muted">No transactions recorded yet for this loan.</p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead>
                    <tr className="border-b border-border text-xs uppercase tracking-wide text-muted">
                      <th className="pb-2 pr-4 font-medium">Reference</th>
                      <th className="pb-2 pr-4 font-medium">Type</th>
                      <th className="pb-2 pr-4 font-medium">Amount</th>
                      <th className="pb-2 pr-4 font-medium">Status</th>
                      <th className="pb-2 font-medium">Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.map((t) => (
                      <tr key={t.id} className="border-b border-border/60 last:border-0">
                        <td className="py-2.5 pr-4 font-mono text-xs text-muted">{t.referenceNumber}</td>
                        <td className="py-2.5 pr-4 text-ink">{t.transactionType}</td>
                        <td className="py-2.5 pr-4"><Money value={t.amount} /></td>
                        <td className="py-2.5 pr-4"><StatusBadge status={t.status} /></td>
                        <td className="py-2.5 text-muted">{new Date(t.transactionDate).toLocaleString("en-IN")}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </div>
      )}
    </div>
  );
}
