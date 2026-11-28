import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import OfferList from "../components/ListOffer.tsx";
import RequestList from "../components/ListRequest.tsx";
import offerService from "../services/offer-requestService.tsx";
import { AxiosResponse } from "axios";
import { Offer } from "../types/OfferTypes.tsx";
import { Request } from "../types/RequestTypes.tsx";

const MyOfferRequestPage = () => {
    const [offers, setOffers] = useState<Offer[]>([]);
    const [requests, setRequests] = useState<Request[]>([]);
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate(); // 🚀 React Router für Navigation

    useEffect(() => {
        const fetchOffers = async () => {
            try {
                const [offersResponse, requestResponse]: [AxiosResponse, AxiosResponse] = await Promise.all([
                    offerService.getMyOffers(),
                    offerService.getMyRequests(),
                ]);
                setOffers(offersResponse.data);
                setRequests(requestResponse.data);
            } catch (err: any) {
                setError(err.message || "Ein Fehler ist aufgetreten");
            }
        };
        fetchOffers();
    }, []);

    return (
        <>
            <div className="container-fluid mt-4">

                {/* 🚀 Call-to-Action Buttons für die Erstellung */}
                <div className="d-flex justify-content-between align-items-center">
                    <div className="w-50 d-flex justify-content-center">
                        <button className="btn btn-dark" onClick={() => navigate("/create-offer")}>
                             Angebot erstellen
                        </button>
                    </div>
                    <div className="w-50 d-flex justify-content-center">
                        <button className="btn btn-dark" onClick={() => navigate("/create-request")}>
                             Anfrage erstellen
                        </button>
                    </div>
                </div>

                <div className="row">
                    <div className="col-md-6">
                        <div className="card shadow-lg mt-4">
                            <div className="card-header bg-dark text-white text-center">
                                <h2>Angebote</h2>
                            </div>
                            <div className="card-body">
                                <div className="text-center mb-4">
                                    <OfferList offers={offers} error={error} iseditable ={true} isAccepted = {true} />
                                </div>
                            </div>
                        </div>
                    </div>
                    <div className="col-md-6">
                        <div className="card shadow-lg mt-4">
                            <div className="card-header bg-dark text-white text-center">
                                <h2>Anfragen</h2>
                            </div>
                            <div className="card-body">
                                <div className="text-center mb-4">
                                    <RequestList requests={requests} error={error} iseditable ={true} isAccepted = {false}/>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </>
    );
};

export default MyOfferRequestPage;
