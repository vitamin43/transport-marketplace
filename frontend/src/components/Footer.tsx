import React from 'react';
import { Link } from 'react-router-dom';

const Footer: React.FC = () => {
    return (
        <footer style={{
            textAlign: 'center',
            marginTop: '2rem',
            padding: '1rem 0',
            backgroundColor: '#f8f9fa',
            borderTop: '1px solid #ddd'
        }}>
            <div>
                <Link to="/privacy-policy" style={{ marginRight: '1rem', color: '#007bff', textDecoration: 'none' }}>
                    Datenschutzerklärung
                </Link>
                <Link to="/imprint" style={{ marginRight: '1rem', color: '#007bff', textDecoration: 'none' }}>
                    Impressum
                </Link>
                <Link to="/terms-and-conditions" style={{ color: '#007bff', textDecoration: 'none' }}>
                    AGB
                </Link>
            </div>
            <div style={{ marginTop: '0.5rem', fontSize: '0.9em', color: '#666' }}>
                © 2025, created by WhyAI
            </div>
        </footer>
    );
};

export default Footer;
