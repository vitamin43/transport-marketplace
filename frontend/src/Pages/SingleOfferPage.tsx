import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { Offer } from "../types/OfferTypes";
import OfferList from "../components/ListOffer";
import offerService from "../services/offer-requestService.tsx";

const SingleOfferPage = () => {
    const { id } = useParams<{ id: string }>(); // ID aus URL holen
    const [offers, setOffers] = useState<Offer[]>([]);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (id) {
            offerService.getOfferById(Number(id))
                .then(response => setOffers([response.data]))
                .catch(err => setError(err.message || "Fehler beim Laden des Angebots"));
        }
    }, [id]);

    if (error) {
        return <div className="alert alert-danger">Fehler: {error}</div>;
    }

    if (offers.length === 0) {
        return <div className="text-center mt-4">Lädt...</div>;
    }

    return (
        <div className="container mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Angebot #{id}</h2>
                </div>
                <div className="card-body">
                    <OfferList offers={offers} iseditable = {false} isAccepted = {false}/>
                </div>
            </div>
        </div>
    );
};

export default SingleOfferPage;
