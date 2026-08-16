import { useState } from "react";
import { useAuth } from "../context/AuthContext";
import { Card, Field, Input, Select, Button, ErrorBanner } from "./ui";

const EMPLOYMENT_TYPES = ["SALARIED", "SELF_EMPLOYED", "BUSINESS_OWNER", "STUDENT", "UNEMPLOYED"];

const EMPTY_REGISTER_FORM = {
  fullName: "",
  email: "",
  password: "",
  phone: "",
  panNumber: "",
  annualIncome: "",
  employmentType: "SALARIED",
  creditScore: "",
};

export default function AuthScreen() {
  const { login, register } = useAuth();
  const [mode, setMode] = useState("login"); // "login" | "register"
  const [loginForm, setLoginForm] = useState({ email: "", password: "" });
  const [registerForm, setRegisterForm] = useState(EMPTY_REGISTER_FORM);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  async function handleLogin(e) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await login(loginForm.email, loginForm.password);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleRegister(e) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await register({
        ...registerForm,
        annualIncome: Number(registerForm.annualIncome),
        creditScore: Number(registerForm.creditScore),
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function updateRegister(field, value) {
    setRegisterForm((f) => ({ ...f, [field]: value }));
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-base px-4 py-12">
      <div className="w-full max-w-md">
        <div className="mb-8 text-center">
          <div className="mx-auto mb-3 flex h-11 w-11 items-center justify-center rounded-xl border border-gold/40 bg-gold/10">
            <span className="font-display text-xl font-semibold text-gold">L</span>
          </div>
          <div className="font-display text-2xl font-semibold text-ink">Lending Desk</div>
          <div className="mt-1 text-sm text-muted">Digital underwriting, run in the open.</div>
        </div>

        <Card>
          <div className="mb-6 flex rounded-xl border border-border bg-surface2 p-1">
            <button
              onClick={() => {
                setMode("login");
                setError(null);
              }}
              className={`flex-1 rounded-lg py-2 text-sm font-medium transition ${
                mode === "login" ? "bg-gold text-base" : "text-muted hover:text-ink"
              }`}
            >
              Log in
            </button>
            <button
              onClick={() => {
                setMode("register");
                setError(null);
              }}
              className={`flex-1 rounded-lg py-2 text-sm font-medium transition ${
                mode === "register" ? "bg-gold text-base" : "text-muted hover:text-ink"
              }`}
            >
              Register
            </button>
          </div>

          <ErrorBanner message={error} onDismiss={() => setError(null)} />

          {mode === "login" ? (
            <form onSubmit={handleLogin} className="space-y-4">
              <Field label="Email">
                <Input
                  required
                  type="email"
                  value={loginForm.email}
                  onChange={(e) => setLoginForm((f) => ({ ...f, email: e.target.value }))}
                  placeholder="anita@example.com"
                />
              </Field>
              <Field label="Password">
                <Input
                  required
                  type="password"
                  value={loginForm.password}
                  onChange={(e) => setLoginForm((f) => ({ ...f, password: e.target.value }))}
                  placeholder="••••••••"
                />
              </Field>
              <Button type="submit" disabled={loading} className="w-full">
                {loading ? "Signing in…" : "Log in"}
              </Button>
            </form>
          ) : (
            <form onSubmit={handleRegister} className="space-y-4">
              <Field label="Full name">
                <Input required value={registerForm.fullName} onChange={(e) => updateRegister("fullName", e.target.value)} placeholder="Anita Sharma" />
              </Field>
              <Field label="Email">
                <Input required type="email" value={registerForm.email} onChange={(e) => updateRegister("email", e.target.value)} placeholder="anita@example.com" />
              </Field>
              <Field label="Password" hint="At least 8 characters">
                <Input required type="password" minLength={8} value={registerForm.password} onChange={(e) => updateRegister("password", e.target.value)} placeholder="••••••••" />
              </Field>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Phone">
                  <Input required value={registerForm.phone} onChange={(e) => updateRegister("phone", e.target.value)} placeholder="9876543210" />
                </Field>
                <Field label="PAN" hint="AAAAA9999A">
                  <Input required value={registerForm.panNumber} onChange={(e) => updateRegister("panNumber", e.target.value.toUpperCase())} placeholder="ABCPS1234D" maxLength={10} />
                </Field>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Annual income (₹)">
                  <Input required type="number" min="1" value={registerForm.annualIncome} onChange={(e) => updateRegister("annualIncome", e.target.value)} placeholder="900000" />
                </Field>
                <Field label="Credit score">
                  <Input required type="number" min="300" max="900" value={registerForm.creditScore} onChange={(e) => updateRegister("creditScore", e.target.value)} placeholder="780" />
                </Field>
              </div>
              <Field label="Employment type">
                <Select value={registerForm.employmentType} onChange={(e) => updateRegister("employmentType", e.target.value)}>
                  {EMPLOYMENT_TYPES.map((t) => (
                    <option key={t} value={t}>
                      {t.replace("_", " ")}
                    </option>
                  ))}
                </Select>
              </Field>
              <Button type="submit" disabled={loading} className="w-full">
                {loading ? "Creating account…" : "Create account"}
              </Button>
            </form>
          )}
        </Card>
      </div>
    </div>
  );
}
