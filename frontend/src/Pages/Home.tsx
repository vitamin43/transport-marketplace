import {useContext, useEffect, useState} from "react";
import offerService from "../services/offer-requestService.tsx";
import {AxiosResponse} from "axios";
import {Offer} from "../types/OfferTypes.tsx";
import {Request} from "../types/RequestTypes.tsx";
import OfferListPublic from "../components/ListOfferPublic.tsx";
import RequestListPublic from "../components/ListRequestPublic.tsx";
import { AuthContext } from "../context/AuthContext";

const Home = () => {
    const [offers, setOffers] = useState<Offer[]>([]);
    const [requests, setRequests] = useState<Request[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [openevlas, setopenevals] = useState<number>(0)
    const { isAuthenticated, logout } = useContext(AuthContext);


    useEffect(() => {
        const fetchOffers = async () => {
            try {
                const [offersResponse, requestResponse]: [AxiosResponse, AxiosResponse] = await Promise.all([
                    offerService.getAllOffers(),
                    offerService.getAllRequests(),
                ]);
                setOffers(offersResponse.data);
                setRequests(requestResponse.data);
            } catch (err: any) {
                setError(err.message || "Ein Fehler ist aufgetreten");
            }
        };
        fetchOffers();

        const fetchevals = async () => {
            try {
                const [getOwnedAllRequestFinishedResponse, getAcceptedAllRequestFinishedResponse,getAcceptedAllOfferFinishedResponse,getOwnedAllOfferFinishedResponse]: [AxiosResponse, AxiosResponse,AxiosResponse, AxiosResponse] = await Promise.all([
                    offerService.getOwnedAllRequestFinished(),
                    offerService.getAcceptedAllRequestFinished(),
                    offerService.getAcceptedAllOfferFinished(),
                    offerService.getOwnedAllOfferFinished(),
                ]);
                if (Array.isArray(getOwnedAllRequestFinishedResponse.data) && getOwnedAllRequestFinishedResponse.data.length > 0) {
                    setopenevals(openevlas+getOwnedAllRequestFinishedResponse.data.length);
                }
                if (Array.isArray(getAcceptedAllRequestFinishedResponse.data) && getAcceptedAllRequestFinishedResponse.data.length > 0) {
                    setopenevals(openevlas+getAcceptedAllRequestFinishedResponse.data.length);
                }
                if (Array.isArray(getAcceptedAllOfferFinishedResponse.data) && getAcceptedAllOfferFinishedResponse.data.length > 0) {
                    setopenevals(openevlas+getAcceptedAllOfferFinishedResponse.data.length);
                }
                if (Array.isArray(getOwnedAllOfferFinishedResponse.data) && getOwnedAllOfferFinishedResponse.data.length > 0) {
                    setopenevals(openevlas+getOwnedAllOfferFinishedResponse.data.length);
                }

            } catch (err: any) {
                setError(err.message || "Ein Fehler ist aufgetreten");
            }
        };
        if(isAuthenticated){
            fetchevals();
        }
        
    }, [isAuthenticated]);
    //openevlas !> 0

    return (
        <>
            {openevlas > 0 && isAuthenticated &&     
            <div className="modal-overlay" >
                <div className="modal-content">
                    Sie haben offene Evaluationen
                    <button type="button" className="btn btn-secondary ms-2" onClick={() => window.location.href='/evaluate' }>Zu Evaluationen gehen</button>
                </div>
            </div>}
            <div className="container-fluid mt-4">
                <div className="row">
                    <div className="col-md-6">
                        <div className="card shadow-lg mt-4">
                            <div className="card-header bg-dark text-white text-center">
                                <h2>Angebote</h2>
                            </div>
                            <div className="card-body">
                                <div className="text-center mb-4">
                                    <OfferListPublic offers={offers} error={error} />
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
                                    <RequestListPublic requests={requests} error={error} />
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </>
    );

};

export default Home;
