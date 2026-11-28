import React from "react";

interface MarketingConsentProps {
    acceptMarketing: boolean;
    setAcceptMarketing: (value: boolean) => void;
}

const MarketingConsent: React.FC<MarketingConsentProps> = ({ acceptMarketing, setAcceptMarketing }) => {
    return (
        <div className="mb-3 form-check">
            <input type="checkbox" className="form-check-input" id="marketingConsent" checked={acceptMarketing}
                   onChange={(e) => setAcceptMarketing(e.target.checked)}/>
            <label className="form-check-label" htmlFor="marketingConsent">Ich möchte personalisierte E-Mail-Werbung von
                cargonaut.com erhalten.</label>
        </div>
    );
};

export default MarketingConsent;
