import { useState } from "react";
import { api } from "../api/client";
import { Card, SectionLabel, Field, Input, Button, ErrorBanner } from "./ui";
import { ArrowLeft } from "lucide-react";

const EMPTY_FORM = { loanAmount: "", tenureMonths: "", purpose: "" };

export default function ApplyPanel({ onApplied, onBack }) {
  const [form, setForm] = useState(EMPTY_FORM);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const created = await api.applyForLoan({
        loanAmount: Number(form.loanAmount),
        tenureMonths: Number(form.tenureMonths),
        purpose: form.purpose,
      });
      onApplied(created);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div>
      <button onClick={onBack} className="mb-6 flex items-center gap-1.5 text-sm text-muted hover:text-ink">
        <ArrowLeft size={14} />
        Back to my loans
      </button>

      <Card className="max-w-xl">
        <SectionLabel
          eyebrow="New application"
          title="Submit a loan application"
          description="Filed under your account — no applicant ID needed."
        />
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
        <form onSubmit={handleSubmit} className="grid gap-4 sm:grid-cols-2">
          <Field label="Loan amount (₹)">
            <Input required type="number" min="1000" value={form.loanAmount} onChange={(e) => update("loanAmount", e.target.value)} placeholder="150000" />
          </Field>
          <Field label="Tenure (months)">
            <Input required type="number" min="3" max="360" value={form.tenureMonths} onChange={(e) => update("tenureMonths", e.target.value)} placeholder="18" />
          </Field>
          <div className="sm:col-span-2">
            <Field label="Purpose">
              <Input required value={form.purpose} onChange={(e) => update("purpose", e.target.value)} placeholder="Home renovation" />
            </Field>
          </div>

          <div className="sm:col-span-2 mt-2">
            <Button type="submit" disabled={loading}>
              {loading ? "Submitting…" : "Submit application"}
            </Button>
          </div>
        </form>
      </Card>
    </div>
  );
}
