import { useState } from 'react';

import useClickOutside from '../UseClickOutside';

const useDashboardIndividualPanel = (handleSelectIndividualImport) => {

    const [menuOpen, setMenuOpen] = useState(false);
    const menuRef = useClickOutside(menuOpen, () => setMenuOpen(false));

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