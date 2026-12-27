import { useState } from 'react';

import useClickOutside from '../UseClickOutside';

const useSketchActions = (handleImport, handleSelectImport) => {

    const [openMenu, setOpenMenu] = useState(null);
    const menuRef = useClickOutside(openMenu !== null, () => setOpenMenu(null));

    const handleToggleMenu = (menu) => {
        setOpenMenu(current => current === menu ? null : menu);
    };

    const handleBankSelected = (bank) => {
        setOpenMenu(null);
        handleImport(bank);
    };

    const handleImportSelected = (importId) => {
        setOpenMenu(null);
        handleSelectImport(importId);
    };

    return {
        openMenu,
        menuRef,
        handleToggleMenu,
        handleBankSelected,
        handleImportSelected
    };
};

export default useSketchActions;