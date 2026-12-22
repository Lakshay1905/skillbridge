import { reactive, watch, type WatchSource } from "vue";
import { isAxiosError } from "axios";

export function useFormErrors() {
  const errors = reactive<Record<string, string>>({});

  function clear() {
    for (const key of Object.keys(errors)) delete errors[key];
  }

  function set(field: string, message: string) {
    errors[field] = message;
  }

  function fromServer(error: unknown, knownFields: string[]): boolean {
    if (!isAxiosError(error)) return false;
    const fields = (
      error.response?.data as { fields?: Record<string, string> } | undefined
    )?.fields;
    if (!fields) return false;
    let used = false;
    for (const [field, message] of Object.entries(fields)) {
      if (knownFields.includes(field)) {
        errors[field] = message;
        used = true;
      }
    }
    return used;
  }

  function clearOnChange(sources: Record<string, WatchSource>) {
    for (const [field, source] of Object.entries(sources)) {
      watch(source, () => {
        delete errors[field];
      });
    }
  }

  return { errors, clear, set, fromServer, clearOnChange };
}
