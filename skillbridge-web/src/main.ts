import { createApp } from "vue";
import { createPinia } from "pinia";
import PrimeVue from "primevue/config";
import ToastService from "primevue/toastservice";
import ConfirmationService from "primevue/confirmationservice";
import "primeicons/primeicons.css";
import "./style.css";

import App from "./App.vue";
import router from "./router";
import { SkillBridgePreset } from "./theme/preset";
import { setUnauthorizedHandler } from "./api/http";
import { useAuthStore } from "./stores/auth";

const app = createApp(App);
app.use(createPinia());
app.use(router);
app.use(PrimeVue, {
  theme: {
    preset: SkillBridgePreset,
    options: { darkModeSelector: ".app-dark" },
  },
});
app.use(ToastService);
app.use(ConfirmationService);

setUnauthorizedHandler(() => {
  useAuthStore().logout();
  router.push({ name: "login" });
});

app.mount("#app");
