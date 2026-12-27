import { useState } from 'react';

import useClickOutside from '../UseClickOutside';

const useDashboardGlobalPanel = (handleAddImport, handleRemoveImport) => {

    const [openMenu, setOpenMenu] = useState(null);
    const menuRef = useClickOutside(openMenu !== null, () => setOpenMenu(null));

    const handleToggleMenu = (menu) => {
        setOpenMenu(current => current === menu ? null : menu);
    };

    const handleAddSelected = (importId) => {
        setOpenMenu(null);
        handleAddImport(importId);
    };

    const handleRemoveSelected = (importId) => {
        setOpenMenu(null);
        handleRemoveImport(importId);
    };

    return {
        openMenu,
        menuRef,
        handleToggleMenu,
        handleAddSelected,
        handleRemoveSelected
    };
};

export default useDashboardGlobalPanel;