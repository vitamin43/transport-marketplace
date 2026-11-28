import {Link} from "react-router-dom";
import EditRequest from "./EditRequest.tsx"
import React, {useEffect, useState } from "react";
import axios, { AxiosResponse } from "axios";
import CreateLocation from "./Location.tsx";
import { useNavigate } from "react-router-dom";
import {Request,Location,User} from "../types/RequestTypes.tsx";
import requestService from "../services/offer-requestService.tsx";
import EvaluateDriver from "./EvalDriver.tsx";
import EvaluatePassenger from "./EvalPassenger.tsx";

interface RequestListProps {
    requests: Request[];
    error?: string | null;
    iseditable: boolean;
    isAccepted: boolean;
    isdriver:boolean
}

const RequestList: React.FC<RequestListProps> = ({requests,iseditable,isAccepted,isdriver}) => {
const [request , setRequest] = useState<Request>();
const [evalDriver,setEvalDriver] = useState<boolean>(false);
const[editing,setEditingStatus] = useState<boolean>(false);
const[editingId , setEditingId] = useState<number>(0);
const [error, setError] = useState<string | null>(null);
const [success, setSuccess] = useState<string | null>(null);
const token = localStorage.getItem("token");
const [user,setUser] = useState({
    ID: 0,
    email: "",
    firstName: "",
    lastName: "",

});
const [formData, setFormData] = useState({
    ID: 0,
    negotiable: false,
    pricePeople: 0,
    priceCargoPerVolume: 0,
    restrictions: "",
    requestedCapacityPeople: 0,
    requestedCapacityWeight: 0,
    requestedVolume: 0,
    startDate: "",
    endDate: "" ,
    user: user,
});

function setInitialFormData(request:Request){
    formData.ID = request.ID;
    console.log(request.ID)
    console.log(formData.ID)
        const safeStartDate:string = request.startDate!;
        const safeEndDate:string = request.endDate!;
        formData.negotiable = request.negotiable;
        formData.pricePeople = request.pricePeople;
        formData.priceCargoPerVolume = request.priceCargoPerVolume;
        formData.restrictions = request.restrictions;
        formData.requestedCapacityPeople = request.requestedCapacityPeople;
        formData.requestedCapacityWeight = request.requestedCapacityWeight;
        formData.requestedVolume = request.requestedVolume;
        formData.startDate = safeStartDate;
        formData.endDate = safeEndDate;
        formData.user = request.user
    }


const handleCancelEdit= ()=>{
    setEditingStatus(!editing);
};
const handlechangeEvalDriver= (request:Request)=>{
    setEvalDriver(!evalDriver);
    setRequest(request)
};

const returnsignelEvaluatePassenger= (evalid:number)=>{
    setEvalDriver(!evalDriver);
    const AddEvalPassangerToRequest = async () => {
        const token = localStorage.getItem("token");
        if (!token) {
            setError("Kein Token gefunden. Bitte einloggen.");
            return;
        }

        try {
            const response = await axios.put("https://localhost:8443/private/Request/add/ep/"+request?.ID.toString(10)+"?epid="+evalid.toString(10), {},{
                headers: { Authorization: `Bearer ${token}` },
            });
            window.location.reload();
        } catch (err) {
            console.log(err)
        }
    };

    AddEvalPassangerToRequest();
};

const returnsignelEvaluateDriver= (evalid:number)=>{
    setEvalDriver(!evalDriver);
    const AddEvalDriverToRequest = async () => {
        const token = localStorage.getItem("token");
        if (!token) {
            setError("Kein Token gefunden. Bitte einloggen.");
            return;
        }

        try {
            const response = await axios.put("https://localhost:8443/private/Request/add/ed/"+request?.ID.toString(10)+"?edid="+evalid.toString(10), {},{
                headers: { Authorization: `Bearer ${token}` },
            });
            window.location.reload();
        } catch (err) {
            console.log(err)
        }
    };

    AddEvalDriverToRequest();
};

    return (
        <div className="container-fluid mt-4">
            <ul style={{ listStyleType: 'none', padding: 0 }}>
                {Array.isArray(requests) && requests.length > 0 &&requests.map((request) => (
                    <li key={request.ID} style={{ marginBottom: '20px', border: '1px solid #ccc', padding: '10px', borderRadius: '5px' }}>
                        {editing && request.ID === editingId? <EditRequest formData = {formData} startLocation={request.startLocation} endLocation={request.endLocation} zwischenstopps={request.locationInbetween} handleCancelEdit = {handleCancelEdit}/> : 
                        <div style={{ display: 'flex', flexDirection: 'column' }}>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Anfrage-ID:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.ID}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Benutzer:</strong>
                                <span style={{marginLeft: '10px'}}>
                                    <Link to={`/publicprofile/${request.user.email}`} style={{color: 'inherit', textDecoration: 'none'}}>
                                        {request.user.firstName} {request.user.lastName} ({request.user.email})
                                    </Link>
                                </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Startdatum:</strong>
                                <span style={{marginLeft: '10px'}}>{request.startDate}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Enddatum:</strong>
                                <span style={{marginLeft: '10px'}}>{request.endDate}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Verhandelbar:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.negotiable ? "Ja" : "Nein"}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Preis pro Person:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.pricePeople} €</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Preis pro Frachtvolumen:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.priceCargoPerVolume} €/m³</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Angeforderte Kapazität (Gewicht):</strong>
                                <span style={{ marginLeft: '10px' }}>{request.requestedCapacityWeight} kg</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Angeforderte Kapazität (Personen):</strong>
                                <span style={{ marginLeft: '10px' }}>{request.requestedCapacityPeople}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Angefordertes Volumen:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.requestedVolume} m³</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Akzeptiert:</strong>
                                <span style={{ marginLeft: '10px' }}>
                                {request.accepted === null ? "Ausstehend" : request.accepted ? "Ja" : "Nein"}
                            </span>
                            </div>
                            <h4 style={{ marginTop: '10px' }}>Standorte:</h4>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Startort:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.startLocation.adress}, {request.startLocation.country}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Zielort:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.endLocation.adress}, {request.endLocation.country}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Zwischenstopps:</strong>
                                <span style={{ marginLeft: '10px' }}>
                                {request.locationInbetween.length > 0 ? (
                                    request.locationInbetween.map((location, index) => (
                                        <span key={index}>
                                            {location.adress}, {location.country}
                                            {index < request.locationInbetween.length - 1 && <br />}
                                        </span>
                                    ))
                                ) : (
                                    "Keine Zwischenstopps"
                                )}
                            </span>
                            </div>
                            {!isdriver && evalDriver && <div> 
                                <EvaluatePassenger returnsignel = {returnsignelEvaluatePassenger}/>

                                <button type="button" onClick={() =>handlechangeEvalDriver(request)} className="btn btn-secondary"> Cancle</button>
                                        </div> }
                            {!isdriver && <button type="button" onClick={() =>handlechangeEvalDriver(request)} className="btn btn-secondary"> Bewerte Fahrer</button>}



                            {isdriver && evalDriver && <div> 
                                <EvaluateDriver returnsignel = {returnsignelEvaluateDriver}/>

                                <button type="button" onClick={() =>handlechangeEvalDriver(request)} className="btn btn-secondary"> Cancle</button>
                                        </div> }
                            {isdriver && <button type="button" onClick={() =>handlechangeEvalDriver(request)} className="btn btn-secondary"> Bewerte Passagier</button>}
                        </div>}
                    </li>
                ))}
            </ul>
        </div>
    );
};

export default RequestList;
