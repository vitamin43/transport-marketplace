import {Link} from "react-router-dom";
import {Offer} from "../types/OfferTypes.tsx";
import React, {useState} from "react";
import EditOffer from "./EditOffers.tsx"
import axios, { AxiosResponse } from "axios";

interface OfferListProps {
    offers: Offer[];
    error?: string | null;
    iseditable: boolean;
    isAccepted: boolean;
}

const OfferList: React.FC<OfferListProps> = ({ offers, iseditable,isAccepted }) => {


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
        remainingCapacityPeople: 0,
        remainingCapacityWeight: 0,
        remainingVolume: 0,
        startDate: "",
        endDate: "" ,
        user: user,
    });
    
    function setInitialFormData(offer:Offer){
        formData.ID = offer.ID;
        console.log(offer.ID)
        console.log(formData.ID)
            const safeStartDate:string = offer.startDate!;
            const safeEndDate:string = offer.endDate!;
            formData.negotiable = offer.negotiable;
            formData.pricePeople = offer.pricePeople;
            formData.priceCargoPerVolume = offer.priceCargoPerVolume;
            formData.restrictions = offer.restrictions;
            formData.remainingCapacityPeople = offer.remainingCapacityPeople;
            formData.remainingCapacityWeight = offer.remainingCapacityWeight;
            formData.remainingVolume = offer.remainingVolume;
            formData.startDate = safeStartDate;
            formData.endDate = safeEndDate;
            formData.user = offer.user
        }
    
const handleEdit = (offer:Offer) => {
    setEditingStatus(!editing);
    setEditingId(offer.ID)
    offers.map((current) =>{
        if(current.ID === offer.ID){
            setInitialFormData(current)
        }
    })
};
const handleCancelEdit= ()=>{
    setEditingStatus(!editing);
};

const handleStatus= async (offer:Offer)=>{
    try {
        setError(null);
        setSuccess(null);
        // Send POST request
        const response = await axios.put(
            `https://localhost:8443/private/Offer/add/a/${offer.ID}`,{},{
                headers: {
                Authorization: `Bearer ${token}`,
            }}
        );

        setSuccess("Offer Status updated successfully!");
        console.log("Response:", response.data);
        window.location.reload();
    } catch (error: any) {
        setError(error.message || "An error occurred while creating the offer.");
    }
};
    

    return (
        <div className="container-fluid mt-4">
            <ul style={{listStyleType: 'none', padding: 0}}>
                {Array.isArray(offers) && offers.length > 0 && offers.map((offer) => (
                    <li key={offer.ID}
                        style={{marginBottom: '20px', border: '1px solid #ccc', padding: '10px', borderRadius: '5px'}}>
                            {editing && offer.ID === editingId? <EditOffer formData = {formData} startLocation={offer.startLocation} endLocation={offer.endLocation} zwischenstopps={offer.locationInbetween} handleCancelEdit = {handleCancelEdit} vehicle={offer.assignedVehicle}/> : 
                        <div style={{display: 'flex', flexDirection: 'column'}}>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Angebot-ID:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.ID}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Benutzer:</strong>
                                <span style={{marginLeft: '10px'}}>
                                    <Link to={`/publicprofile/${offer.user.email}`} style={{color: 'inherit', textDecoration: 'none'}}>
                                        {offer.user.firstName} {offer.user.lastName} ({offer.user.email})
                                    </Link>
                                </span>
                            </div>

                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Startdatum:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.startDate}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Enddatum:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.endDate}</span>
                            </div>

                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verhandelbar:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.negotiable ? "Ja" : "Nein"}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Preis pro Person:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.pricePeople} €</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Preis pro Frachtvolumen:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.priceCargoPerVolume} €/m³</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verbleibende Kapazität
                                    (Gewicht):</strong>
                                <span style={{marginLeft: '10px'}}>{offer.remainingCapacityWeight} kg</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verbleibende Kapazität
                                    (Personen):</strong>
                                <span style={{marginLeft: '10px'}}>{offer.remainingCapacityPeople}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verbleibendes Volumen:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.remainingVolume} m³</span>
                            </div>
                            <h4 style={{marginTop: '10px'}}>Fahrzeuginformation:</h4>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Marke:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.assignedVehicle.brand}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Modell:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.assignedVehicle.model}</span>
                            </div>
                            <h4 style={{marginTop: '10px'}}>Standorte:</h4>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Startort:</strong>
                                <span style={{marginLeft: '10px'}}>
                                {offer.startLocation.adress}, {offer.startLocation.country}
                            </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Zielort:</strong>
                                <span style={{marginLeft: '10px'}}>
                                {offer.endLocation.adress}, {offer.endLocation.country}
                            </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Zwischenstopps:</strong>
                                <span style={{marginLeft: '10px'}}>
                                {offer.locationInbetween.length > 0 ? (
                                    offer.locationInbetween.map((location, index) => (
                                        <span key={index}>
                                            {location.adress}, {location.country}
                                            {index < offer.locationInbetween.length - 1 && <br/>}
                                        </span>
                                    ))
                                ) : (
                                    "Keine Zwischenstopps"
                                )}
                            </span>
                            </div>
                            <h4 style={{marginTop: '10px'}}>Aktueller Status:</h4>
                            <div style={{textAlign: 'center', marginBottom: '5px'}}>
                                <span>{offer.current}</span>
                            </div>
                            {iseditable && <button type="button" onClick={() =>handleEdit(offer)} className="btn btn-secondary">Bearbeiten</button> }
                            {iseditable && isAccepted && offer.current != "completed"&&<button type="button" onClick={() =>handleStatus(offer)} className="btn btn-secondary">Status Fortschreiten</button> }
                        </div>}
                    </li>
                ))}
            </ul>
        </div>
    );
};

export default OfferList;
