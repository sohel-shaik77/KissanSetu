
import { Routes, Route, Navigate } from "react-router-dom";

import { getUser } from "./session";
import Login from "./pages/Login";
import Register from "./pages/Register";
import SellerDashboard from "./pages/SellerDashboard";
import CustomerDashboard from "./pages/CustomerDashboard";

const Guarded = ({ role, page }) =>
  getUser(role)?.id ? page : <Navigate to="/" replace />;

function App() {
  return (
    <Routes>
      <Route path="/" element={<Login />} />

      <Route path="/register" element={<Register />} />

      <Route
        path="/seller-dashboard"
        element={<Guarded role="seller" page={<SellerDashboard />} />}
      />

      <Route
        path="/customer-dashboard"
        element={<Guarded role="customer" page={<CustomerDashboard />} />}
      />

      <Route
        path="*"
        element={<Navigate to="/" replace />}
      />
    </Routes>
  );
}

export default App;
