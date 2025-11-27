import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const NavBar: React.FC = () => {
    const { pathname } = useLocation();

    // Assuming your AuthContext exposes role and an isAuthenticated flag (or you can infer from role)
    const { role, isAuthenticated, logout } = useAuth() as {
        role: 'ADMIN' | 'CLIENT' | null;
        isAuthenticated?: boolean;
        logout: () => void;
    };

    const isLoggedIn = Boolean(isAuthenticated ?? role); // fallback to role if isAuthenticated isn't provided
    const isAuthPage = pathname === '/login' || pathname === '/register';

    const NavLink: React.FC<{ to: string; label: string; exact?: boolean }> = ({ to, label, exact }) => {
        const active = exact ? pathname === to : pathname === to || pathname.startsWith(to + '/');
        return (
            <Link
                to={to}
                className={active ? 'active' : ''}
                aria-current={active ? 'page' : undefined}
            >
                {label}
            </Link>
        );
    };

    return (
        <header className="navbar">
            <div className="navbar-inner">
                <div className="flex items-center gap-4">
                    <div className="brand-pill">Energy Manager</div>

                    <nav className="nav">
                        <NavLink to="/" label="Dashboard" exact />

                        {/* Visible to any logged-in user */}
                        {isLoggedIn && <NavLink to="/profile" label="My Profile" />}

                        {/* Admin-only */}
                        {role === 'ADMIN' && (
                            <>
                                <NavLink to="/users" label="Users" />
                                <NavLink to="/devices" label="Devices" />
                            </>
                        )}

                        {/* Admin & Client */}
                        {(role === 'ADMIN' || role === 'CLIENT') && (
                            <>
                                <NavLink to="/my-devices" label="My Devices" />
                                <NavLink to="/monitoring" label="Monitoring" />
                            </>
                        )}
                    </nav>
                </div>

                {!isAuthPage && isLoggedIn && (
                    <div className="flex items-center gap-3">
                        <span className={`badge ${role === 'ADMIN' ? 'admin' : 'client'}`}>{role}</span>
                        <button className="btn" onClick={logout}>Logout</button>
                    </div>
                )}
            </div>
        </header>
    );
};

export default NavBar;
