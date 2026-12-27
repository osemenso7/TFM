import { useState, useRef, useEffect } from 'react';

const useDashboardIndividualPanel = (handleSelectIndividualImport) => {

    const menuRef = useRef(null);
    const [menuOpen, setMenuOpen] = useState(false);

    useEffect(() => {
        const handleClickOutside = (event) => {
            if (menuRef.current && !menuRef.current.contains(event.target)) {
                setMenuOpen(false);
            }
        };

        document.addEventListener('mousedown', handleClickOutside);

        return () => {
            document.removeEventListener('mousedown', handleClickOutside);
        };
    }, []);

    const handleToggleMenu = () => {
        setMenuOpen(current => !current);
    };

    const handleSelectImport = (importId) => {
        setMenuOpen(false);
        handleSelectIndividualImport(importId);
    };

    return {
        menuOpen,
        menuRef,
        handleToggleMenu,
        handleSelectImport
    };
};

export default useDashboardIndividualPanel;