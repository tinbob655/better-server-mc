import React, {useState} from "react";
import useMinecraft from "../../../hooks/useMinecraft.ts";
import FancyButton from "../../../components/fancyButton/FancyButton.tsx";
import {useServerStatus} from "../../../context/serverStatus/ServerStatusContext.tsx";
import {parseAxiosError} from "../../../functions/parseAxiosError.ts";

type Operation = 'START' | 'STOP' | 'RESTART';

export default function OperationButtons(): React.ReactElement {

    const {stopMCServer, startMCServer, restartMCServer} = useMinecraft();
    const status = useServerStatus();

    const [operationError, setOperationError] = useState<string | null>(null);
    const [operationSuccess, setOperationSuccess] = useState<string | null>(null);
    const [operationPending, setOperationPending] = useState<Operation | null>(null);
    const [locked, setLocked] = useState<boolean>(false);

    function operation(operation: Operation): void {
        setLocked(true);
        setOperationError(null);
        setOperationSuccess(null);
        setOperationPending(operation);

        let func: () => Promise<void>;
        switch (operation) {
            case "START": func = startMCServer; break;
            case "STOP": func = stopMCServer; break;
            case "RESTART": func = restartMCServer; break;
        }

        func()
            .then(() => setOperationSuccess(`Successful server ${operation.toLowerCase()}`))
            .catch(err => setOperationError(parseAxiosError(err)))
            .finally(() => setOperationPending(null));

        //enforce no spam
        setTimeout(() => {
            setLocked(false);
        }, 5000);
    }

    return (
        <React.Fragment>
            <div className={"operationButtonsWrapper"}>
                <FancyButton
                    label={operationPending === "STOP" ? "loading..." : "Stop server"}
                    onClick={() => operation("STOP")}
                    disabled={!status?.online || locked}
                />
                <FancyButton
                    label={operationPending === "START" ? "loading..." : "Start server"}
                    onClick={() => operation("START")}
                    disabled={status?.online || locked}
                />
                <FancyButton
                    label={operationPending === "RESTART" ? "loading..." : "Restart server"}
                    onClick={() => operation("RESTART")}
                    disabled={locked}
                />
            </div>

            {operationError && <p className={"alignRight errorText"}>{operationError}</p>}
            {operationSuccess && <p className={"alignRight successText"}>{operationSuccess}</p>}
        </React.Fragment>
    )
}