import { useToast } from "primevue/usetoast";
import { getErrorMessage } from "@/api/http";

export function useNotify() {
  const toast = useToast();

  function success(message: string) {
    toast.add({ severity: "success", summary: message, life: 3000 });
  }

  function error(err: unknown) {
    toast.add({
      severity: "error",
      summary: "Error",
      detail: getErrorMessage(err),
      life: 5000,
    });
  }

  return { success, error };
}
