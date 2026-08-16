import { useState } from "react";
import { AuthProvider, useAuth } from "./context/AuthContext";
import AuthScreen from "./components/AuthScreen";
import NavBar from "./components/NavBar";
import Dashboard from "./components/Dashboard";
import ApplyPanel from "./components/ApplyPanel";
import WorkspacePanel from "./components/WorkspacePanel";

function AppShell() {
  const { user, loading } = useAuth();
  // "dashboard" | "apply" | { view: "workspace", loanId }
  const [view, setView] = useState("dashboard");

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-base">
        <p className="text-sm text-muted">Loading…</p>
      </div>
    );
  }

  if (!user) {
    return <AuthScreen />;
  }

  return (
    <div className="min-h-screen bg-base">
      <NavBar />

      <main className="mx-auto max-w-6xl px-6 py-10">
        {view === "dashboard" && (
          <Dashboard
            onSelectLoan={(loanId) => setView({ view: "workspace", loanId })}
            onNewApplication={() => setView("apply")}
          />
        )}

        {view === "apply" && (
          <ApplyPanel
            onApplied={(loan) => setView({ view: "workspace", loanId: loan.id })}
            onBack={() => setView("dashboard")}
          />
        )}

        {typeof view === "object" && view.view === "workspace" && (
          <WorkspacePanel loanId={view.loanId} onBack={() => setView("dashboard")} />
        )}
      </main>

      <footer className="border-t border-border py-8 text-center text-xs text-muted">
        Fintech Digital Lending API Service — built by Lalit Suthar
      </footer>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AppShell />
    </AuthProvider>
  );
}
