import React, {lazy} from 'react';
import {Route, Routes} from 'react-router';

//import all pages
const Home = lazy(() => import('./pages/home/Home.tsx'));
const Account = lazy(() => import('./pages/account/Account.tsx'));
const Map = lazy(() => import('./pages/map/Map.tsx'));
const News = lazy(() => import('./pages/news/News.tsx'));
const Polls = lazy(() => import('./pages/polls/Polls.tsx'));
const ServerStatus = lazy(() => import('./pages/serverStatus/ServerStatus.tsx'));
const Suggestions = lazy(() => import('./pages/suggestions/Suggestions.tsx'));
const Players = lazy(() => import('./pages/players/Players.tsx'));
const Leaderboards = lazy(() => import("./pages/leaderboards/Leaderboards.tsx"));
const Wiki = lazy(() => import("./pages/wiki/Wiki.tsx"));
const Admin = lazy(() => import('./pages/admin/Admin.tsx'));
const PrivacyPolicy = lazy(() => import("./pages/privacyPolicy/PrivacyPolicy.tsx"));
const TermsOfService = lazy(() => import("./pages/termsOfService/TermsOfService.tsx"));

const pageInfo: [string, React.ComponentType][] = [
    ['', Home],
    ['account', Account],
    ['map', Map],
    ['news', News],
    ['polls', Polls],
    ['serverStatus', ServerStatus],
    ['suggestions', Suggestions],
    ['players', Players],
    ['leaderboards', Leaderboards],
    ['wiki', Wiki],
    ['admin', Admin],
    ['privacyPolicy', PrivacyPolicy],
    ['termsOfService', TermsOfService],
];

export default function AllRoutes(): React.ReactElement {

    return (
        <Routes>
            {pageInfo.map(([path, Component]) =>
                <Route key={path} path={`/${path}`} element={<Component/>} />
            )}
        </Routes>
    )
}