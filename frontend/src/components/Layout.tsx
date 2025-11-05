import React from 'react';
import NavBar from './NavBar';

const Layout: React.FC<{ children: React.ReactNode }> = ({ children }) => (
    <div>
        <NavBar />
        <main className="container">
            {children}
        </main>
    </div>
);
export default Layout;
