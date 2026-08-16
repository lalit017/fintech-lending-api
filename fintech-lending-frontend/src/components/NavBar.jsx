import { useAuth } from "../context/AuthContext";
import { LogOut } from "lucide-react";

export default function NavBar() {
  const { user, logout } = useAuth();

  return (
    <header className="border-b border-border bg-base/95 backdrop-blur">
      <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-5">
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-lg border border-gold/40 bg-gold/10">
            <span className="font-display text-lg font-semibold text-gold">L</span>
          </div>
          <div>
            <div className="font-display text-lg font-semibold leading-none text-ink">Lending Desk</div>
            <div className="text-[11px] uppercase tracking-[0.2em] text-muted">Digital Underwriting</div>
          </div>
        </div>

        {user && (
          <div className="flex items-center gap-4">
            <div className="text-right">
              <div className="text-sm text-ink">{user.fullName}</div>
              <div className="text-xs text-muted">{user.email}</div>
            </div>
            <button
              onClick={logout}
              className="flex h-9 w-9 items-center justify-center rounded-lg border border-border text-muted transition hover:border-rejected/40 hover:text-rejected"
              title="Log out"
            >
              <LogOut size={16} />
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
