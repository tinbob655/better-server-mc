import React from 'react';
import PageHeader from "../../components/PageHeader.tsx";

export default function PrivacyPolicy(): React.ReactElement {

    return (
        <React.Fragment>
            <PageHeader title={"Privacy policy"} subtitle={"Boring legal stuff"} />

            <h1>
                This is ugly, I don't care.
            </h1>

            <h2>Privacy Policy</h2>
            <p><strong>Last updated:</strong> 30 December 2026</p>

            <h2>1. Introduction</h2>
            <p>Welcome to Better Server, available at <a href="https://better-server.com">https://better-server.com</a> ("Better Server", "we", "us" or "our").</p>
            <p>This Privacy Policy explains how we collect, use, store and protect personal information when you visit or use our website and services.</p>
            <p>We are committed to respecting your privacy and handling personal information in accordance with applicable data protection legislation, including the UK General Data Protection Regulation (UK GDPR) and the Data Protection Act 2018.</p>

            <h2>2. Who We Are</h2>
            <p>The data controller responsible for personal information processed through Better Server is:</p>
            <ul>
                <li><strong>Service:</strong> Better Server</li>
                <li><strong>Website:</strong> https://better-server.com</li>
            </ul>

            <h2>3. Information We Collect</h2>
            <h2>3.1 Account Information</h2>
            <p>When you register or authenticate using an available login method, we may collect:</p>
            <ul>
                <li>Your username.</li>
                <li>Your account identifier.</li>
                <li>Your authentication provider and associated account identifier.</li>
                <li>Account creation and last-login information.</li>
            </ul>
            <p>If you use a third-party authentication provider, such as Google, certain account information may be supplied by that provider when you authenticate.</p>
            <p>We do not receive or store your third-party account password when using OAuth authentication.</p>

            <h2>3.2 Technical Information</h2>
            <p>When you access Better Server, we may automatically collect technical information, including:</p>
            <ul>
                <li>IP address.</li>
                <li>Browser and device information.</li>
                <li>Operating system.</li>
                <li>Access timestamps.</li>
                <li>Error reports and diagnostic information.</li>
                <li>Security and authentication logs.</li>
            </ul>
            <p>This information helps us maintain the security, reliability and functionality of the service.</p>

            <h2>3.3 Service and Administrative Information</h2>
            <p>Where applicable, we may process information associated with the management of your Minecraft server, including:</p>
            <ul>
                <li>Server configuration and status information.</li>
                <li>Administrative actions performed through the dashboard.</li>
                <li>Commands submitted through the interface.</li>
                <li>Relevant operational and error logs.</li>
            </ul>

            <h2>3.4 Cookies and Authentication Data</h2>
            <p>Better Server may use cookies or similar technologies to maintain authenticated sessions, remember authentication state, protect accounts against unauthorised access and support essential website functionality.</p>
            <p>Where authentication cookies are used, they may contain or reference session or authentication information.</p>

            <h2>4. How We Use Your Information</h2>
            <p>We use personal information for the following purposes:</p>
            <ul>
                <li>Creating and maintaining user accounts.</li>
                <li>Authenticating users and maintaining secure sessions.</li>
                <li>Providing Minecraft server management functionality.</li>
                <li>Maintaining website and account security.</li>
                <li>Diagnosing errors and improving service reliability.</li>
                <li>Responding to enquiries and support requests.</li>
                <li>Complying with applicable legal obligations.</li>
            </ul>
            <p>We process this information under appropriate lawful bases, including contractual necessity, legitimate interests and legal obligations, as applicable.</p>
            <p>Where we rely on legitimate interests, these include maintaining a secure, reliable service, preventing unauthorised access and protecting our systems.</p>

            <h2>5. Third-Party Services</h2>
            <h2>5.1 Authentication Providers</h2>
            <p>If you choose to authenticate using a third-party provider, such as Google, that provider will process information in accordance with its own privacy policy.</p>
            <ul>
                <li><a href="https://policies.google.com/privacy">Google Privacy Policy</a></li>
            </ul>
            <p>We may receive information such as your email address, display name and provider-specific account identifier.</p>
            <p>We do not control how these providers independently process your information.</p>

            <h2>5.2 Infrastructure and Hosting</h2>
            <p>Our website and associated services may rely on third-party infrastructure providers for hosting, networking, storage and security.</p>
            <p>These providers may process technical information, including IP addresses and server logs, where necessary to deliver their services.</p>

            <h2>6. Sharing Your Information</h2>
            <p>We do not sell your personal information.</p>
            <p>We may share personal information with:</p>
            <ul>
                <li>Service providers who help operate and maintain Better Server.</li>
                <li>Authentication providers when you choose to use their login services.</li>
                <li>Authorities or other organisations where disclosure is required by law.</li>
                <li>Relevant parties where necessary to protect our legal rights, users or systems.</li>
            </ul>
            <p>We do not otherwise disclose personal information to third parties for their independent marketing purposes.</p>

            <h2>7. International Data Transfers</h2>
            <p>Some third-party providers may process personal information outside the United Kingdom.</p>
            <p>Where personal information is transferred internationally, we will ensure that an appropriate transfer mechanism or safeguard is in place, as required by applicable data protection legislation.</p>

            <h2>8. Data Retention</h2>
            <p>We retain personal information only for as long as reasonably necessary for the purposes described in this policy, unless a longer retention period is required by law.</p>
            <ul>
                <li>Account information is retained while your account remains active.</li>
                <li>Authentication and security logs are retained for as long as reasonably necessary for security and troubleshooting.</li>
                <li>Operational logs are retained according to their operational purpose.</li>
                <li>Information associated with deleted accounts is deleted or anonymised within a reasonable period, subject to legal obligations and legitimate security requirements.</li>
            </ul>

            <h2>9. Data Security</h2>
            <p>We take reasonable technical and organisational measures to protect personal information against unauthorised access, accidental loss or destruction, unauthorised alteration and unlawful disclosure.</p>
            <p>These measures may include encrypted connections, access controls, authentication protections and appropriate server security practices.</p>
            <p>However, no internet-based service can guarantee absolute security.</p>

            <h2>10. Your Data Protection Rights</h2>
            <p>Under applicable data protection legislation, you may have the right to:</p>
            <ul>
                <li><strong>Access:</strong> Request a copy of personal information we hold about you.</li>
                <li><strong>Rectification:</strong> Request correction of inaccurate or incomplete information.</li>
                <li><strong>Erasure:</strong> Request deletion of your personal information in certain circumstances.</li>
                <li><strong>Restriction:</strong> Request that we restrict the processing of your information.</li>
                <li><strong>Objection:</strong> Object to certain processing activities, particularly where we rely on legitimate interests.</li>
                <li><strong>Portability:</strong> Request your information in a portable format where applicable.</li>
                <li><strong>Withdraw consent:</strong> Where processing is based on consent, withdraw that consent at any time.</li>
            </ul>
            <p>To exercise these rights, contact us using the contact information in Section 2.</p>
            <p>We may need to verify your identity before fulfilling a request.</p>
            <p>You also have the right to complain to the Information Commissioner's Office (ICO): <a href="https://ico.org.uk/make-a-complaint/">https://ico.org.uk/make-a-complaint/</a>.</p>

            <h2>11. Children's Privacy</h2>
            <p>Better Server is not specifically directed at children.</p>
            <p>We do not knowingly collect personal information from children where doing so would be contrary to applicable law.</p>
            <p>If you believe a child has provided personal information in circumstances where it should not have been collected, please contact us.</p>

            <h2>12. Changes to This Policy</h2>
            <p>We may update this Privacy Policy from time to time to reflect changes to our services, practices or legal obligations.</p>
            <p>Any changes will be published on this page, together with an updated revision date.</p>

            <h2>13. Contact</h2>
            <p>If you have questions, concerns or requests regarding this Privacy Policy or the handling of your personal information, please contact us:</p>
            <p><strong>Website:</strong> <a href="https://better-server.com">https://better-server.com</a></p>
        </React.Fragment>
    )
}