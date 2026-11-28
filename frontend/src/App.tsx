import React from 'react';
import { BrowserRouter as Router, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from "./context/AuthContext";
import Login from './Pages/Login.tsx';
import Register from './Pages/Register.tsx';
import ProfileSelf from "./Pages/ProfileSelf.tsx";
import ProfilePublic from "./Pages/PublicProfilePage.tsx";
import Home from './Pages/Home.tsx';
import Picture from './components/Picture.tsx';
import InitializeExperience from './Pages/InitializeExperience.tsx';
import Eval from './Pages/Evaluations.tsx';
import Layout from "./components/Layout";
import Messenger from "./Pages/Messenger.tsx";
import PublicProfilePage from "./Pages/PublicProfilePage.tsx";
import Imprint from "./Pages/Imprint.tsx";
import TermsAndConditions from "./Pages/TermsAndConditions.tsx";
import PrivacyPolicy from "./Pages/PrivacyPolicy.tsx";
import TopUpPage from "./Pages/TopUpPage.tsx";
import CreateOfferPage from "./Pages/CreateOfferPage.tsx";
import CreateRequestPage from "./Pages/CreateRequestPage.tsx";
import MyOfferRequestPage from "./Pages/MyOfferRequestPage.tsx";
import SingleOfferPage from "./Pages/SingleOfferPage.tsx";
import SingleRequestPage from "./Pages/SingleRequestPage.tsx";
import MyAcceptedOfferRequestPage from "./Pages/MyAcceptedOfferRequestPage.tsx";


const App: React.FC = () => {
    return (
        <AuthProvider>
            <Router>
                <Routes>
                    <Route path="/" element={<Navigate to="/dashboard" />} />
                    <Route path="/" element={<Layout/>}>
                        <Route path="*" element={<Navigate to="/dashboard"/>}/>
                        <Route path="/dashboard" element={<Home/>}/>
                        <Route path="/myOfferRequest" element={<MyOfferRequestPage/>}/>
                        <Route path="/myAcceptedOR" element={<MyAcceptedOfferRequestPage/>}/>
                        <Route path="/create-offer" element={<CreateOfferPage />} />
                        <Route path="/create-request" element={<CreateRequestPage />} />
                        <Route path="/login" element={<Login/>}/>
                        <Route path="/profile" element={<ProfileSelf/>}/>
                        <Route path="/publicprofile" element={<ProfilePublic/>}/>
                        <Route path="/picture" element={<Picture/>}/> //TODO:Entfernen
                        <Route path="/messenger" element={<Messenger/>}/>
                        <Route path="/publicprofile/:email" element={<PublicProfilePage />} />
                        <Route path="/imprint" element={<Imprint/>}/>
                        <Route path="/privacy-policy" element={<PrivacyPolicy/>}/>
                        <Route path="/terms-and-conditions" element={<TermsAndConditions/>}/>
                        <Route path="/topup" element={<TopUpPage />} />
                        <Route path="/evaluate" element={<Eval/>}/>
                    </Route>
                    <Route path="/register" element={<Register/>}/>
                    <Route path="/experience" element={<InitializeExperience/>}/>
                    <Route path="/offer/:id" element={<SingleOfferPage />} />
                    <Route path="/request/:id" element={<SingleRequestPage />} />
                </Routes>
            </Router>
        </AuthProvider>
    );
};

export default App;