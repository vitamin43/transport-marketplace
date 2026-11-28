import React, {useEffect, useState } from "react";
import axios, { AxiosResponse } from "axios";
import CreateLocation from "./Location.tsx";
import { useNavigate } from "react-router-dom";
import {Offer,Location, User, Vehicle} from "../types/OfferTypes.tsx";
import offerService from "../services/offer-requestService.tsx";


interface OfferListProps {
    formData:{
        ID: number;
        negotiable: boolean;
        pricePeople: number;
        priceCargoPerVolume: number;
        restrictions: string;
        remainingCapacityPeople: number;
        remainingCapacityWeight: number;
        remainingVolume: number;
        startDate: string;
        endDate: string;
        user: User;
      }
    startLocation:Location;
    endLocation:Location;
    zwischenstopps:Location[];
    error?: string | null;
    handleCancelEdit:any;
    vehicle:Vehicle
}


const EditOffer: React.FC<OfferListProps> = ({formData,startLocation,endLocation,zwischenstopps,handleCancelEdit,vehicle}) => {

    const [externalformData, setFormData] = useState(formData);

    //const safeRequest:Request = request!;
    const [newstartLocation, setStartLocation] = useState<string>(startLocation.id.toString(10));
    const [newendLocation, setEndLocation] = useState<string>(endLocation.id.toString(10));
    const [vehicleId, setVehicleId] = useState<string>(vehicle.ID.toString(10));
    var tmp:string = ""
    const newZwischenstoppscalc = zwischenstopps.map((current) => {
        tmp = tmp+','+current.id.toString(10)
    });
    if(tmp.charAt(0) === ','){
        tmp = tmp.substring(1);
    }
    
    const [newzwischenstopps, setZwischenstopps] = useState<string>(tmp); // Optional
    const[changingVehicle, setChangeVehicle] = useState<boolean>(false);

    const navigate = useNavigate();
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const token = localStorage.getItem("token");
    const [locationsCreatedStart, setLocationsCreatedStart ] = useState(true);
    const [locationsCreatedEnd, setLocationsCreatedEnd ] = useState(true);
    const [locationsCreatedLSB, setLocationsCreatedLSB ] = useState(true);
    const [locationsLSBList, setLSBList ] = useState(false);
    const [vehicles, setVehicles] = useState<any[]>([]);


    

    useEffect(() => {
        const fetchVehicles = async () => {
            const token = localStorage.getItem("token");
            if (!token) {
                setError("Kein Token gefunden. Bitte einloggen.");
                return;
            }

            try {
                const response = await axios.get("https://localhost:8443/private/vehicle", {
                    headers: { Authorization: `Bearer ${token}` },
                });
                setVehicles(response.data);

            } catch (err) {
                setError("Fehler beim Laden der Fahrzeugdaten.");
                console.error(err);
            }
        };

        fetchVehicles();
    }, []);


    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData((prevData) => ({
            ...prevData,
            [name]: name === "negotiable" ? value === "true" : value, // Handle boolean for negotiable
        }));
    };

    const handleEditRequest = async () => {
        try {
            setError(null);
            setSuccess(null);

            // Validate start and end location
            const startLocationId = localStorage.getItem(newstartLocation);
            const endLocationId = localStorage.getItem(newendLocation);

            if (!startLocationId) {
                throw new Error("Start location not found in localStorage");
            }
            if (!endLocationId) {
                throw new Error("End location not found in localStorage");
            }
            if(new Date(formData.startDate) < new Date() ||new Date(formData.endDate) < new Date()  ){
                throw new Error('Start/End Datum müssen in der Zukunft liegen');
            }
            // Build query parameters
            const params = new URLSearchParams();
            params.append("startLocation", startLocationId);
            params.append("endLocation", endLocationId);
            if (newzwischenstopps) {
                params.append("lsb", newzwischenstopps);
            }
            params.append("vehicleId",vehicleId);

            // Send POST request
            const response = await axios.put(
                `https://localhost:8443/private/Offer/add/?${params.toString()}`,
                externalformData,{
                headers: {
                    Authorization: `Bearer ${token}`,
                }}
            );

            setSuccess("Request Edited successfully!");
            console.log("Response:", response.data);
            navigate("/myOfferRequest");
            handleCancelEdit();
            window.location.reload();
        } catch (error: any) {
            setError(error.message || "An error occurred while creating the offer.");
        }
    };

    const handleCancel = () => {
        setStartLocation("");
        setEndLocation("");
        setZwischenstopps("");
        setFormData(
            formData);
        setError(null);
        setSuccess(null);
        handleCancelEdit();
    };

    /*const handleLocationCreatedSignal= (startId:any,endId:any,zwischenstoppIdArray:any) => {
        setLocationsCreated(!locationsCreated);
        setStartLocation(startId);
        setEndLocation(endId)
        setZwischenstopps(zwischenstoppIdArray.slice(1).join(', '))
    };*/

    const handleChangeStart= () => {
        setLocationsCreatedStart(!locationsCreatedStart);
    };
    const handleChangeEnd= () => {
        setLocationsCreatedEnd(!locationsCreatedEnd);
    };
    const handleChangeLSB= () => {
        setLocationsCreatedLSB(!locationsCreatedLSB);
    };
    const handleChangeLSBlist= () => {
        setLSBList(!locationsLSBList);
    };
    const handleChangeVehicleStatus= () => {
        setChangeVehicle(!changingVehicle)
    };
    
    const handleLocationCreatedStart= (startId:Location, endId: number, zwischenstoppIdArray: number[]) => {
        setLocationsCreatedStart(!locationsCreatedStart);
        setStartLocation(startId.id.toString(10));
        startLocation.adress = startId.adress;
        startLocation.country = startId.country;
        startLocation.plz = startId.plz;
        startLocation.staate = startLocation.staate;
    };

    // they all use start id since i use start id as a catch all send over watever, 
    // should be improved in the next refactor, but its 2 in the morning and i cant be botherd
    const handleLocationCreatedEnd= (startId:Location, endId: number, zwischenstoppIdArray: number[]) => {
        setLocationsCreatedEnd(!locationsCreatedEnd);
        setEndLocation(startId.id.toString(10));
        endLocation.adress = startId.adress;
        endLocation.country = startId.country;
        endLocation.plz = startId.plz;
        endLocation.staate = startLocation.staate;
    };

    const handleLocationCreatedLSB= (startId:Location, endId: number, zwischenstoppIdArray: number[]) => {
        setLocationsCreatedLSB(!locationsCreatedLSB);
        var tmp = newzwischenstopps + ',' + startId.id.toString(10)
        if(tmp.charAt(0) === ','){
            tmp = tmp.substring(1);
        }
        setZwischenstopps(tmp);
        zwischenstopps.push(startId)
    };


    const handleChangeLSBDelete= (index:number) => {
        zwischenstopps[index]
        var array = newzwischenstopps.split(',');
        var indextoberemoved = array.findIndex((current) => current === zwischenstopps[index].id.toString(10))
        array = array.splice(indextoberemoved,1)
        setZwischenstopps(array.join(','))
        zwischenstopps = zwischenstopps.splice(index,1)

    };

    const handleChangeVehicle= (newvehicle:Vehicle) => {
        setChangeVehicle(!changingVehicle)
        vehicle.ID = newvehicle.ID
        vehicle.area = newvehicle.area
        vehicle.brand = newvehicle.brand
        vehicle.cooling = newvehicle.cooling
        vehicle.maxCargoWeight = newvehicle.maxCargoWeight
        vehicle.maxNumberOfPeople = newvehicle.maxNumberOfPeople
        vehicle.model = newvehicle.model
        vehicle.other = newvehicle.other
        vehicle.vehicleWeight = newvehicle.vehicleWeight
        setVehicleId(vehicle.ID.toString(10));

    };
    


    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Anfrage editieren</h2>
                </div>
                <div className="card-body">
                    <form onSubmit={(e) => {
                        e.preventDefault();
                        handleEditRequest();
                    }}>
                        <div style={{ display: 'flex', marginBottom: '5px' }}>
                            {!locationsCreatedStart ? <CreateLocation onSendSignal={handleLocationCreatedStart} type= {1}/> : 
                                <div>
                                    <strong style={{ width: '300px', textAlign: 'left' }}>Startort:</strong>
                                    <span style={{ marginLeft: '10px' }}>{startLocation.adress}, {startLocation.country}</span>
                                    <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeStart}>Ändern</button>
                                </div>
                            }
                        </div>
                        {!locationsCreatedStart && <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeStart}>Abbrechen</button>}
                        
                        <div style={{ display: 'flex', marginBottom: '5px' }}>
                            {!locationsCreatedEnd ? <CreateLocation onSendSignal={handleLocationCreatedEnd} type= {2}/> : 
                                <div>
                                    <strong style={{ width: '300px', textAlign: 'left' }}>Zielort:</strong>
                                    <span style={{ marginLeft: '10px' }}>{endLocation.adress}, {endLocation.country}</span>
                                    <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeEnd}>Ändern</button>
                                </div>
                            }
                        </div>
                        {!locationsCreatedEnd && <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeEnd}>Abbrechen</button>}
                        
                            <div className="dropdown">
                                <button type="button" onClick={handleChangeLSBlist}>Zwischenstoppliste</button>
                                {locationsCreatedLSB && <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeLSB}>Zwischenstopp hinzufügen</button>}
                                {!locationsCreatedLSB && <CreateLocation onSendSignal={handleLocationCreatedLSB} type= {3}/>}
                                {!locationsCreatedLSB && <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeLSB}>Abbrechen</button>}
                        
                                 {locationsLSBList ? (
                                 <ul className="menu" >
                                    <strong style={{ width: '300px', textAlign: 'left' }}>Zwischenstopps:</strong>
                                    <span style={{ marginLeft: '10px' , textAlign: 'left' }}>
                                    {zwischenstopps.length > 0 ? (
                                    zwischenstopps.map((location, index) => (
                                        <span key={index}  style={{  textAlign: 'left' }}>
                                            <li className="menu-item">
                                                {location.adress}, {location.country}
                                                {locationsCreatedEnd && <button type="button" className="btn btn-secondary ms-2" onClick={() => handleChangeLSBDelete(index)}>Löschen</button>}
                        
                                            </li>
                                            {index < zwischenstopps.length - 1 && <br />}

                                        </span>
                                    ))
                                ) : (
                                    "Keine Zwischenstopps"
                                )}
                            </span>
                                </ul>
                                ) : null}
                            </div>



                                {!changingVehicle ?  
                                    <div>
                                        <h4 style={{marginTop: '10px'}}>Fahrzeuginformation:</h4>
                                        <div style={{display: 'flex', marginBottom: '5px'}}>
                                            <strong style={{width: '300px', textAlign: 'left'}}>Marke:</strong>
                                            <span style={{marginLeft: '10px'}}>{vehicle.brand}</span>
                                        </div>
                                        <div style={{display: 'flex', marginBottom: '5px'}}>
                                            <strong style={{width: '300px', textAlign: 'left'}}>Modell:</strong>
                                            <span style={{marginLeft: '10px'}}>{vehicle.model}</span>
                                        </div>
                                        <button type="button" className="btn btn-secondary ms-2" onClick={handleChangeVehicleStatus}>ändern</button>
                                    </div>

                                :<div className="card-body">
                                    <h3 className="text-center">Wähle ein Fahrzeug</h3>
                                    {error && <p className="text-danger">{error}</p>}
                                    <div className="row">
                                        {vehicles.map((vehicle) => (
                                            <div key={vehicle.ID} className="col-md-4">
                                                <div className="card mb-3 p-3" style={{ cursor: "pointer" }} onClick={() => {
                                                    handleChangeVehicle(vehicle);
                                                }}>
                                                    <h5>{vehicle.brand} {vehicle.model}</h5>
                                                    <p><strong>ID:</strong> {vehicle.ID}</p>
                                                    <p><strong>Gewicht:</strong> {vehicle.vehicleWeight} kg</p>
                                                    <p><strong>Fläche:</strong> {vehicle.area} m²</p>
                                                    <p><strong>Max. Zuladung:</strong> {vehicle.maxCargoWeight} kg</p>
                                                    <p><strong>Kühlung:</strong> {vehicle.cooling ? "Ja" : "Nein"}</p>
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                </div>}


                        
                        <div className="mb-3">
                            <label className="form-label" htmlFor="negotiable">
                                Verhandelbar:
                                <input
                                    type="checkbox"
                                    className="form-check-input ms-2"
                                    id="negotiable"
                                    checked={externalformData.negotiable}
                                    onChange={(e) => setFormData({...formData, negotiable: e.target.checked})}
                                />
                            </label>
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="pricePeople">Preis pro Person:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="pricePeople"
                                min = "0"
                                value={externalformData.pricePeople}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="priceCargoPerVolume">Preis pro Frachtvolumen:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="priceCargoPerVolume"
                                min = "0"
                                value={externalformData.priceCargoPerVolume}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="restrictions">Einschränkungen:</label>
                            <input
                                type="text"
                                className="form-control"
                                name="restrictions"
                                value={externalformData.restrictions}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="remainingCapacityPeople">Verbleibende Kapazität
                                (Personen):</label>
                            <input
                                type="number"
                                className="form-control"
                                name="remainingCapacityPeople"
                                min = "0"
                                value={externalformData.remainingCapacityPeople}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="remainingCapacityWeight">Verbleibende Kapazität
                                (Gewicht):</label>
                            <input
                                type="number"
                                className="form-control"
                                name="remainingCapacityWeight"
                                min = "0"
                                value={externalformData.remainingCapacityWeight}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="remainingVolume">Verbleibendes Volumen:</label>
                            <input
                                type="number"
                                className="form-control"
                                name="remainingVolume"
                                min = "0"
                                value={externalformData.remainingVolume}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="startDate">Startdatum:</label>
                            <input
                                type="date"
                                className="form-control"
                                name="startDate"
                                value={externalformData.startDate}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label" htmlFor="endDate">Enddatum:</label>
                            <input
                                type="date"
                                className="form-control"
                                name="endDate"
                                value={externalformData.endDate}
                                onChange={handleInputChange}
                            />
                        </div>

                        <button type="submit"  className="btn btn-primary">Fertig</button>
                        <button type="button" className="btn btn-secondary ms-2" onClick={handleCancel}>Abbrechen</button>

                        {error && <p className="mt-3 text-danger">{error}</p>}
                        {success && <p className="mt-3 text-success">{success}</p>}
                    </form>
                </div>
            </div>
        </div>
    );
};

export default EditOffer;
