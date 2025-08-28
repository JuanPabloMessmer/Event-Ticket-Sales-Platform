import { useEffect } from "react";
import { useAuth } from "react-oidc-context";
import { useNavigate } from "react-router-dom";

const CallbackPage: React.FC = () => {
  const auth = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    // Nada de signinRedirectCallback: el Provider ya procesa el código
    if (auth.isLoading) return;

    if (auth.isAuthenticated) {
      const redirectPath = localStorage.getItem("redirectPath") || "/";
      localStorage.removeItem("redirectPath");
      navigate(redirectPath, { replace: true });
      return;
    }

    if (auth.error) {
      console.error("OIDC callback error:", auth.error);
      navigate("/", { replace: true });
    }
  }, [auth.isLoading, auth.isAuthenticated, auth.error, navigate]);

  return <p>Completing login...</p>;
};

export default CallbackPage;
