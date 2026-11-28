import React from 'react';
import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';
import Footer from './Footer';
import CookieConsent from './CookieConsent';

const Layout: React.FC = () => {
    return (
        <div style={{
            display: 'flex',
            flexDirection: 'column',
            minHeight: '100vh'
        }}>
            <Navbar />
            <div style={{
                flex: 1,
                paddingTop: '56px'
            }}>
                <Outlet />
            </div>
            <Footer />
            <CookieConsent />
        </div>
    );
};


export default Layout;
