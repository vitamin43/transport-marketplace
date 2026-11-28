import React from "react";

interface PublicProfileInfoProps {
    userData: any;
}

const calculateAge = (birthday: string): number => {
    const birthDate = new Date(birthday);
    const today = new Date();

    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDiff = today.getMonth() - birthDate.getMonth();

    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
        age--;
    }

    return age;
};


const PublicProfileInfo: React.FC<PublicProfileInfoProps> = ({ userData }) => {
    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Benutzerprofil</h2>
                </div>
                <div className="card-body">
                    <div style={{marginLeft: '20px'}}>
                        <div style={{display: 'flex', flexDirection: 'column'}}>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '160px'}}>Vorname:</strong>
                                <span style={{marginLeft: '10px'}}>{userData.firstName}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '160px'}}>Nachname:</strong>
                                <span style={{marginLeft: '10px'}}>{userData.lastName}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '160px'}}>E-Mail:</strong>
                                <span style={{marginLeft: '10px'}}>{userData.email}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '160px' }}>Alter:</strong>
                                    <span style={{ marginLeft: '10px' }}>
                                        {userData.birthday ? calculateAge(userData.birthday) + " Jahre" : "Unbekannt"}
                                    </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '160px'}}>Notiz:</strong>
                                <span style={{marginLeft: '10px'}}>{userData.note}</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default PublicProfileInfo;
