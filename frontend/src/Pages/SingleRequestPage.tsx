import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { Request } from "../types/RequestTypes";
import RequestList from "../components/ListRequest";
import requestService from "../services/offer-requestService.tsx";

const SingleRequestPage = () => {
    const { id } = useParams<{ id: string }>(); // ID aus URL holen
    const [requests, setRequests] = useState<Request[]>([]);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (id) {
            requestService.getRequestById(Number(id))
                .then(response => setRequests([response.data]))
                .catch(err => setError(err.message || "Fehler beim Laden der Anfrage"));
        }
    }, [id]);

    if (error) {
        return <div className="alert alert-danger">Fehler: {error}</div>;
    }

    if (requests.length === 0) {
        return <div className="text-center mt-4">Lädt...</div>;
    }

    return (
        <div className="container mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Anfrage #{id}</h2>
                </div>
                <div className="card-body">
                    <RequestList requests={requests} iseditable = {false} isAccepted = {false}/>
                </div>
            </div>
        </div>
    );
};

export default SingleRequestPage;
