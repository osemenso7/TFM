import { useEffect, useState } from 'react';

const useTemporaryMessage = (duration = 5000) => {
    const [message, setMessage] = useState('');

    useEffect(() => {
        if (!message) {
            return;
        }

        const timeout = setTimeout(() => setMessage(''), duration);

        return () => clearTimeout(timeout);
    }, [message, duration]);

    return [message, setMessage];
};

export default useTemporaryMessage;