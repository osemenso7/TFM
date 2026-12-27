import { Routes, Route, Navigate } from 'react-router-dom';

import { AuthProvider} from './Context/AuthContext';
import { ImportProvider } from './Context/ImportContext';
import { CategoriesProvider } from './Context/CategoriesContext';
import { RulesProvider } from './Context/RulesContext';
import { DashboardProvider } from './Context/DashboardContext';
import useAuth from './Hooks/UseAuth';

import Header from './Components/Header.jsx';
import Login from './Views/Login.jsx';
import Register from './Views/Register.jsx';
import Dashboard from './Views/Dashboard.jsx';
import Sketch from './Views/Sketch.jsx';

function AppContent({ isAuthenticated }) {

     return (
        <div className="App">
            <Header/>
            <Routes>
                <Route 
                    path="/" 
                    element={
                        isAuthenticated 
                            ? <Dashboard/>
                            : <Login/>
                    } 
                />
                <Route 
                    path="/register" 
                    element={
                        isAuthenticated 
                            ? <Dashboard/>
                            : <Register/> 
                    }
                />
                <Route 
                    path="/dashboard" 
                    element={
                        isAuthenticated
                            ? <Dashboard/>
                            : <Navigate to="/" replace/>
                    }/>
                <Route 
                    path="/sketch"
                    element={
                        isAuthenticated
                            ? <Sketch/>
                            : <Navigate to="/" replace/>
                    }
                />
            </Routes>
        </div>
    );
}

function SessionProviders() {
    const { isAuthenticated } = useAuth();

    return (
        <CategoriesProvider key={isAuthenticated}>
            <ImportProvider>
                <RulesProvider>
                    <DashboardProvider>
                        <AppContent isAuthenticated={isAuthenticated}/>
                    </DashboardProvider>
                </RulesProvider>
            </ImportProvider>
        </CategoriesProvider>
    );
}

function App() {
    return (
        <AuthProvider>
            <SessionProviders/>
        </AuthProvider>
    );
}

export default App