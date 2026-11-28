import {useContext, useEffect, useState} from "react";
import offerService from "../services/offer-requestService.tsx";
import {AxiosResponse} from "axios";
import {Offer} from "../types/OfferTypes.tsx";
import {Request} from "../types/RequestTypes.tsx";
import OfferEvalList from "../components/ListOfferEval.tsx";
import RequestEvalList from "../components/ListRequestEval.tsx";
import { AuthContext } from "../context/AuthContext";

const Evaluations = () => {
    const [ownedOffers, setOwnedOffers] = useState<Offer[]>([]);
    const [ownedRequests, setOwnedRequests] = useState<Request[]>([]);
    const [acceptedOffers, setAcceptedOffers] = useState<Offer[]>([]);
    const [acceptedRequests, setAcceptedRequests] = useState<Request[]>([]);
    const [error, setError] = useState<string | null>(null);



    useEffect(() => {
        const fetchevals = async () => {
            try {
                const [getOwnedAllRequestFinishedResponse, getAcceptedAllRequestFinishedResponse,getAcceptedAllOfferFinishedResponse,getOwnedAllOfferFinishedResponse]: [AxiosResponse, AxiosResponse,AxiosResponse, AxiosResponse] = await Promise.all([
                    offerService.getOwnedAllRequestFinished(),
                    offerService.getAcceptedAllRequestFinished(),
                    offerService.getAcceptedAllOfferFinished(),
                    offerService.getOwnedAllOfferFinished(),
                ]);
                setOwnedOffers(getOwnedAllOfferFinishedResponse.data)
                setOwnedRequests(getOwnedAllRequestFinishedResponse.data)
                setAcceptedOffers(getAcceptedAllOfferFinishedResponse.data)
                setAcceptedRequests(getAcceptedAllRequestFinishedResponse.data)
            } catch (err: any) {
                setError(err.message || "Ein Fehler ist aufgetreten");
            }
        };
            fetchevals();
    }, []);

    return (
        <>

            <div className="container-fluid mt-4">
                <div className="row">
                    <h2>Eigene</h2>
                    <div className="col-md-6">
                        <div className="card shadow-lg mt-4">
                            <div className="card-header bg-dark text-white text-center">
                                <h2>Angebote</h2>
                            </div>
                            <div className="card-body">
                                <div className="text-center mb-4">
                                    <OfferEvalList offers={ownedOffers} error={error} iseditable= {false} isAccepted={false} isdriver={true}/>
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
                                    <RequestEvalList requests={ownedRequests} error={error} iseditable= {false} isAccepted={false} isdriver={false}/>
                                </div>
                            </div>
                        </div>
                    </div>

                    <h2>Fremde</h2>
                    <div className="col-md-6">
                        <div className="card shadow-lg mt-4">
                            <div className="card-header bg-dark text-white text-center">
                                <h2>Angebote</h2>
                            </div>
                            <div className="card-body">
                                <div className="text-center mb-4">
                                    <OfferEvalList offers={acceptedOffers} error={error} iseditable= {false} isAccepted={false} isdriver={false}/>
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
                                    <RequestEvalList requests={acceptedRequests} error={error} iseditable= {false} isAccepted={false} isdriver={true}/>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </>
    );

};

export default Evaluations;
