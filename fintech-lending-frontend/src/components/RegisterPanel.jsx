import { useState } from "react";
import { api } from "../api/client";
import { Card, SectionLabel, Field, Input, Select, Button, ErrorBanner } from "./ui";
import { CheckCircle2 } from "lucide-react";

const EMPLOYMENT_TYPES = ["SALARIED", "SELF_EMPLOYED", "BUSINESS_OWNER", "STUDENT", "UNEMPLOYED"];

const EMPTY_FORM = {
  fullName: "",
  email: "",
  phone: "",
  panNumber: "",
  annualIncome: "",
  employmentType: "SALARIED",
  creditScore: "",
};

export default function RegisterPanel({ onRegistered }) {
  const [form, setForm] = useState(EMPTY_FORM);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [registered, setRegistered] = useState(null);

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const user = await api.registerUser({
        ...form,
        annualIncome: Number(form.annualIncome),
        creditScore: Number(form.creditScore),
      });
      setRegistered(user);
      onRegistered?.(user);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="grid gap-6 lg:grid-cols-5">
      <Card className="lg:col-span-3">
        <SectionLabel
          eyebrow="Step 01"
          title="Register an applicant"
          description="Creates the borrower profile every loan application is scored against."
        />
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
        <form onSubmit={handleSubmit} className="grid gap-4 sm:grid-cols-2">
          <Field label="Full name">
            <Input required value={form.fullName} onChange={(e) => update("fullName", e.target.value)} placeholder="Anita Sharma" />
          </Field>
          <Field label="Email">
            <Input required type="email" value={form.email} onChange={(e) => update("email", e.target.value)} placeholder="anita@example.com" />
          </Field>
          <Field label="Phone" hint="10-digit mobile number">
            <Input required value={form.phone} onChange={(e) => update("phone", e.target.value)} placeholder="9876543210" />
          </Field>
          <Field label="PAN number" hint="Format: AAAAA9999A">
            <Input
              required
              value={form.panNumber}
              onChange={(e) => update("panNumber", e.target.value.toUpperCase())}
              placeholder="ABCPS1234D"
              maxLength={10}
            />
          </Field>
          <Field label="Annual income (₹)">
            <Input required type="number" min="1" value={form.annualIncome} onChange={(e) => update("annualIncome", e.target.value)} placeholder="900000" />
          </Field>
          <Field label="Employment type">
            <Select value={form.employmentType} onChange={(e) => update("employmentType", e.target.value)}>
              {EMPLOYMENT_TYPES.map((t) => (
                <option key={t} value={t}>
                  {t.replace("_", " ")}
                </option>
              ))}
            </Select>
          </Field>
          <Field label="Credit score" hint="Bureau score, 300–900">
            <Input required type="number" min="300" max="900" value={form.creditScore} onChange={(e) => update("creditScore", e.target.value)} placeholder="780" />
          </Field>

          <div className="sm:col-span-2 mt-2">
            <Button type="submit" disabled={loading}>
              {loading ? "Registering…" : "Register applicant"}
            </Button>
          </div>
        </form>
      </Card>

      <Card className="lg:col-span-2 flex flex-col justify-center">
        {registered ? (
          <div>
            <div className="mb-4 flex items-center gap-2 text-approved">
              <CheckCircle2 size={20} />
              <span className="text-sm font-medium">Applicant registered</span>
            </div>
            <div className="font-display text-xl text-ink">{registered.fullName}</div>
            <div className="mt-1 text-sm text-muted">{registered.email}</div>
            <div className="mt-4 rounded-lg border border-border bg-surface2 px-4 py-3">
              <div className="text-xs uppercase tracking-wide text-muted">Applicant ID</div>
              <div className="font-mono text-2xl text-gold">{registered.id}</div>
            </div>
            <p className="mt-4 text-sm text-muted">
              Use this ID in <span className="text-ink">New Application</span> to submit a loan request for them.
            </p>
          </div>
        ) : (
          <div className="text-center text-sm text-muted">
            Submit the form to create an applicant profile. Their ID will appear here.
          </div>
        )}
      </Card>
    </div>
  );
}
