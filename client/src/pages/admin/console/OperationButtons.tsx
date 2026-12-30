import React, {useState} from "react";
import useMinecraft from "../../../hooks/useMinecraft.ts";
import FancyButton from "../../../components/fancyButton/FancyButton.tsx";
import {useServerStatus} from "../../../context/serverStatus/ServerStatusContext.tsx";
import {parseAxiosError} from "../../../functions/parseAxiosError.ts";

export default function OperationButtons(): React.ReactElement {

    const {stopMCServer, startMCServer, restartMCServer} = useMinecraft();
    const status = useServerStatus();

    const [operationError, setOperationError] = useState<string | null>(null);
    const [operationSuccess, setOperationSuccess] = useState<string | null>(null);

    function operation(operation: "START" | "STOP" | "RESTART"): void {
        setOperationError(null);
        setOperationSuccess(null);

        let func: () => Promise<void>;
        switch (operation) {
            case "START": func = startMCServer; break;
            case "STOP": func = stopMCServer; break;
            case "RESTART": func = restartMCServer; break;
        }

        func()
            .then(() => setOperationSuccess(`Successful server ${operation.toLowerCase()}`))
            .catch(err => setOperationError(parseAxiosError(err)));
    }

    return (
        <React.Fragment>
            <div className={"operationButtonsWrapper"}>
                <FancyButton label={"Stop server"} onClick={() => operation("STOP")} disabled={!status?.online} />
                <FancyButton label={"Start server"} onClick={() => operation("START")} disabled={status?.online} />
                <FancyButton label={"Restart server"} onClick={() => operation("RESTART")} disabled={!status?.online} />
            </div>

            {operationError && <p className={"alignRight errorText"}>{operationError}</p>}
            {operationSuccess && <p className={"alignRight successText"}>{operationSuccess}</p>}
        </React.Fragment>
    )
}