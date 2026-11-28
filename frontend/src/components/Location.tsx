import React, { useState } from 'react';
import axios from 'axios';

interface CreateLocationProps {
    onSendSignal: (startId: any, endId: number, zwischenstoppIdArray: number[]) => void;
    type:number
}

function CreateLocation({ onSendSignal ,type}: CreateLocationProps) {
    const [formData, setFormData] = useState({
        "country": '',
        "staate": '',
        "adress": '',
        "plz": ''
    });

    const [titleArrayIndex , setTitleIndex] = useState(type == 0? type: type -1);
    const [startId , setStartId] = useState(0);
    const [endId , setEndId] = useState(0);
    const [zwischenstoppIdArray, setZwischenstoppIdArray] = useState([0]);
    const titleArray = ['Startort', 'Zielort', 'Zwischenstopp'];
    var responsdata:Location ;

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData({
            ...formData,
            [name]: value
        });
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        const token = localStorage.getItem("token");
        try {
            const response = await axios.post('https://localhost:8443/private/location', formData, {
                headers: {
                    Authorization: `Bearer ${token}`,
                }
            });
            const { id } = response.data;
            responsdata = response.data;
            localStorage.setItem(id,id);
            if(titleArrayIndex < 2){
                if(titleArrayIndex === 0){
                    setStartId(id);
                }else{
                    setEndId(id);
                }
                setTitleIndex(titleArrayIndex + 1);
            }else{
                const newArray = [...zwischenstoppIdArray];
                newArray.push(id);
                setZwischenstoppIdArray(newArray);
            }
            setFormData({
                country: '',
                staate: '',
                adress: '',
                plz: ''
            });

        if(type != 0){
            handleFinished();
        }
        } catch (error) {
            console.error('Fehler beim Erstellen des Standorts:', error);
            alert('Standort konnte nicht erstellt werden. Bitte versuche es erneut.');
            if(titleArrayIndex > 2){
                setTitleIndex(titleArrayIndex - 1);
            }
        }
    };

    const handleFinished = () => {
        if(type == 0){ 
            onSendSignal(startId, endId, zwischenstoppIdArray);
        }
        if(type == 1){
            onSendSignal(responsdata, endId, zwischenstoppIdArray)
        }
        if(type == 2){
            onSendSignal(responsdata, endId, zwischenstoppIdArray)
        }
        if(type == 3){
            onSendSignal(responsdata, endId, zwischenstoppIdArray)
        }
    };

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>{`Erstelle einen neuen ${titleArray[titleArrayIndex]}`}</h2>
                </div>
                <div className="card-body">
                    <div onSubmit={handleSubmit}>
                        <div className="mb-3">
                            <label className="form-label" htmlFor="country">Land:</label>
                            <input type="text" className="form-control" id="country" name="country" value={formData.country} onChange={handleChange} required />
                        </div>
                        <div className="mb-3">
                            <label className="form-label" htmlFor="staate">Bundesstaat:</label>
                            <input type="text" className="form-control" id="staate" name="staate" value={formData.staate} onChange={handleChange} required />
                        </div>
                        <div className="mb-3">
                            <label className="form-label" htmlFor="adress">Adresse:</label>
                            <input type="text" className="form-control" id="adress" name="adress" value={formData.adress} onChange={handleChange} required />
                        </div>
                        <div className="mb-3">
                            <label className="form-label" htmlFor="plz">PLZ:</label>
                            <input type="text" className="form-control" id="plz" name="plz" value={formData.plz} onChange={handleChange} required />
                        </div>
                        <button type="submit" onClick={handleSubmit} className="btn btn-primary">Standort erstellen</button>
                        {titleArrayIndex === 2 && type === 0 && <button type="button" onClick={handleFinished} className="btn btn-secondary">Fertig</button>}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default CreateLocation;
