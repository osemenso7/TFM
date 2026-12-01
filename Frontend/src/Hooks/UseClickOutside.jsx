import { useRef, useEffect } from 'react';

const useClickOutside = (isActive, onClickOutside) => {

    const ref = useRef(null);

    useEffect(() => {

        if (!isActive) return;

        const handleClick = (event) => {
            if (ref.current && !ref.current.contains(event.target)) {
                onClickOutside();
            }
        };

        document.addEventListener('mousedown', handleClick);

        return () => {
            document.removeEventListener('mousedown', handleClick);
        };

    }, [isActive, onClickOutside]);

    return ref;
};

export default useClickOutside;