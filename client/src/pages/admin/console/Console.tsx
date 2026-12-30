import React, {useState, useEffect} from 'react';
import useMinecraft from "../../../hooks/useMinecraft.ts";
import {useServerStatus} from "../../../context/serverStatus/ServerStatusContext.tsx";
import OperationButtons from "./OperationButtons.tsx";
import './console.scss';
import FormGroup from "../../../components/form/FormGroup.tsx";
import type {RCONRequest} from "../../../types/minecraft";
import {parseAxiosError} from "../../../functions/parseAxiosError.ts";
import FancyButton from "../../../components/fancyButton/FancyButton.tsx";

export default function Console(): React.ReactElement {

    const status = useServerStatus();
    const {doRCON} = useMinecraft();

    const [RCONCommand, setRCONCommand] = useState<string>('');
    const [RCONError, setRCONError] = useState<string | null>(null);
    const [RCONSuccess, setRCONSuccess] = useState<boolean>(false);
    const [RCONLoading, setRCONLoading] = useState<boolean>(false);

    function handleRCONSubmit(): void {
        const request: RCONRequest = {
            command: RCONCommand,
        }
        doRCON(request)
            .then(() => setRCONSuccess(true))
            .catch(err => setRCONError(parseAxiosError(err)))
            .finally(() => setRCONLoading(false));
    }

    //clear messages on RCON command change
    useEffect(() => {
        setRCONError(null);
        setRCONSuccess(false);
    }, [RCONCommand]);

    return (
        <div id={"consoleWrapper"}>
            <div className={"sectionDivider"} style={{marginTop: '1rem', marginBottom: '1rem', height: '2px'}} />
            <OperationButtons/>

            {status?.online ? (
                <div className={"RCONWrapper"}>
                    <FormGroup
                        name={"rcon"}
                        value={RCONCommand}
                        setValue={setRCONCommand}
                        label={"Run a command on the MC server"}
                    />
                    <FancyButton
                        label={"Submit"}
                        onClick={handleRCONSubmit}
                        disabled={RCONLoading}
                        alignment={"RIGHT"}
                    />

                    {RCONError && <p className={"alignRight errorText"}>{RCONError}</p>}
                    {RCONSuccess && <p className={"alignRight successText"}>Command successfully sent!</p>}
                </div>
            ) : (
                <p className={"alignRight"}>
                    Cannot run commands on the MC server at the moment because it is offline...
                </p>
            )}
        </div>
    )
}