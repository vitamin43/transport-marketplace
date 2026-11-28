import React from "react";
import CreateOffer from "../components/CreateOffers.tsx";

const CreateOfferPage: React.FC = () => {
    return (
        <div className="container mt-4">
            <div className="card shadow-lg">
                <div className="card-body">
                    <CreateOffer />
                </div>
            </div>
        </div>
    );
};

export default CreateOfferPage;
