import offerService from "../services/offer-requestService.tsx";
import {AxiosResponse} from "axios";
import {Offer} from "../types/OfferTypes.tsx";
import {Request} from "../types/RequestTypes.tsx";
import {useEffect, useState} from "react";
import OfferList from "../components/ListOffer.tsx";
import RequestList from "../components/ListRequest.tsx";

const MyAcceptedOfferRequestPage = () => {
    const [offers, setOffers] = useState<Offer[]>([]);
    const [requests, setRequests] = useState<Request[]>([]);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const fetchOffers = async () => {
            try {
                const [offersResponse, requestResponse]: [AxiosResponse, AxiosResponse] = await Promise.all([
                    offerService.getMyAcceptedOffers(),
                    offerService.getMyAcceptedRequests(),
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
                <div className="row">
                    <div className="col-md-6">
                        <div className="card shadow-lg mt-4">
                            <div className="card-header bg-dark text-white text-center">
                                <h2>Angebote</h2>
                            </div>
                            <div className="card-body">
                                <div className="text-center mb-4">
                                    <OfferList offers={offers} error={error} iseditable={false} isAccepted={false}/>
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
                                    <RequestList requests={requests} error={error} iseditable={false} isAccepted={true} />
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </>
    );

};

export default MyAcceptedOfferRequestPage;
