import { useEffect, useRef, useState } from 'react';

const useDashboardGlobalPanel = (handleAddImport, handleRemoveImport) => {

    const menuRef = useRef(null);
    const [openMenu, setOpenMenu] = useState(null);

    useEffect(() => {
        const handleClickOutside = (event) => {
            if (menuRef.current && !menuRef.current.contains(event.target)) {
                setOpenMenu(null);
            }
        };

        document.addEventListener('mousedown', handleClickOutside);

        return () => {
            document.removeEventListener('mousedown', handleClickOutside);
        };
    }, []);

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