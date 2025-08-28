import { useEffect, useCallback } from "react";
import { useAuth } from "react-oidc-context";

const LoginPage: React.FC = () => {
  const { isLoading, isAuthenticated, signinRedirect } = useAuth();

  useEffect(() => {
  }, [isAuthenticated]);

  const goToLogin = useCallback(() => {
    signinRedirect();
  }, [signinRedirect]);

  const goToRegister = useCallback(() => {
    signinRedirect({ extraQueryParams: { kc_action: "register" } });
  }, [signinRedirect]);

  const loginWithIdP = useCallback(
    (idpAlias: string) => {
      signinRedirect({ extraQueryParams: { kc_idp_hint: idpAlias } });
    },
    [signinRedirect]
  );

  if (isLoading) return <div>Cargando…</div>;
  if (isAuthenticated) return <div>Ya estás autenticado.</div>;

  return (
    <div className="min-h-screen flex items-center justify-center bg-black text-white">
      <div className="w-full max-w-sm space-y-4">
        <h1 className="text-xl font-bold text-center">Iniciar sesión</h1>

        <button
          className="w-full py-2 rounded bg-white text-black"
          onClick={() => loginWithIdP("google")}
        >
          Continuar con Google
        </button>

        <button
          className="w-full py-2 rounded bg-white text-black"
          onClick={() => loginWithIdP("facebook")}
        >
          Continuar con Facebook
        </button>

        <div className="h-px bg-gray-800 my-2" />

        <button
          className="w-full py-2 rounded bg-purple-600 hover:bg-purple-500"
          onClick={goToLogin}
        >
          Entrar con usuario/clave
        </button>

        <button
          className="w-full py-2 rounded border border-gray-700"
          onClick={goToRegister}
        >
          Crear cuenta
        </button>
      </div>
    </div>
  );
};

export default LoginPage;
