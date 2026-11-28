import { Link } from "react-router-dom";
import {useContext, useEffect, useState} from "react";
import { AuthContext } from "../context/AuthContext";
import "bootstrap/dist/css/bootstrap.min.css";
import userService from "../services/userService.tsx";

const Navbar = () => {
    const { isAuthenticated, logout } = useContext(AuthContext);
    const [isOpen, setIsOpen] = useState(false);
    const [credit, setCredit] = useState<number | null>(null);

    useEffect(() => {
        if (isAuthenticated) {
            userService.getCredit()
                .then(setCredit)
                .catch(() => setCredit(null)); // Falls es einen Fehler gibt, bleibt der Wert null
        }
    }, [isAuthenticated]);

    return (
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-lg fixed-top">
            <div className="container-fluid">
                <Link className="navbar-brand fw-bold" to="/dashboard">MyCargonaut</Link>
                <button className="navbar-toggler" type="button" onClick={() => setIsOpen(!isOpen)}>
                    <span className="navbar-toggler-icon"></span>
                </button>
                <div className={`collapse navbar-collapse ${isOpen ? "show" : ""}`} id="navbarNav">
                    <div className="w-100 d-flex justify-content-end">
                        <ul className="navbar-nav text-end">
                            {!isAuthenticated ? (
                                <>
                                    <li className="nav-item">
                                        <Link className="nav-link text-uppercase" to="/login">Anmelden</Link>
                                    </li>
                                    <li className="nav-item">
                                        <Link className="nav-link text-uppercase" to="/register">Registrieren</Link>
                                    </li>
                                </>
                            ) : (
                                <>
                                    <li className="nav-item">
                                        <Link className="nav-link text-uppercase" to="/profile">Profil</Link>
                                    </li>
                                    <li className="nav-item">
                                        <Link className="nav-link text-uppercase" to="/myOfferRequest">Meine_Angebote_Anfragen</Link>
                                    </li>
                                    <li className="nav-item">
                                        <Link className="nav-link text-uppercase" to="/myAcceptedOR">Akzeptierte_Angebote_Anfragen</Link>
                                    </li>
                                    <li className="nav-item">
                                        <Link className="nav-link text-uppercase" to="/messenger">Nachrichten</Link>
                                    </li>
                                    {credit !== null && (
                                        <li className="nav-item">
                                            <Link to="/topup" className="nav-link text-uppercase small text-warning">
                                                Guthaben: {credit} €
                                            </Link>
                                        </li>
                                    )}
                                    <li className="nav-item">
                                        <Link
                                            className="nav-link text-uppercase text-danger"
                                            to="/logout"
                                            onClick={(e) => {
                                                e.preventDefault();
                                                logout();
                                            }}
                                        >
                                            Abmelden
                                        </Link>
                                    </li>
                                </>
                            )}
                        </ul>
                    </div>
                </div>
            </div>
        </nav>
    );
};

export default Navbar;
