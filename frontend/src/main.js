import { jsx as _jsx } from "react/jsx-runtime";
/**
 * React application entry point
 */
import ReactDOM from 'react-dom/client';
import App from './App';
import './styles/global.css';
const root = document.getElementById('root');
if (!root) {
    throw new Error('Root element not found');
}
ReactDOM.createRoot(root).render(_jsx(App, {}));
//# sourceMappingURL=main.js.map