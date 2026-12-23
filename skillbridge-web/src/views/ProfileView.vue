<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Card from 'primevue/card'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Button from 'primevue/button'
import PageTitle from '@/components/PageTitle.vue'
import FormField from '@/components/FormField.vue'
import SkillSection from '@/components/SkillSection.vue'
import ChangePasswordCard from '@/components/ChangePasswordCard.vue'
import { useAuthStore } from '@/stores/auth'
import { useSkillsStore } from '@/stores/skills'
import { usersApi } from '@/api/users'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'

const auth = useAuthStore()
const skills = useSkillsStore()
const notify = useNotify()

const name = ref(auth.user?.name ?? '')
const city = ref(auth.user?.city ?? '')
const bio = ref(auth.user?.bio ?? '')
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ name, city, bio })

async function save() {
  clear()
  if (!name.value.trim()) {
    errors.name = 'Name is required'
    return
  }
  saving.value = true
  try {
    auth.setUser(await usersApi.updateMe({ name: name.value, city: city.value, bio: bio.value }))
    notify.success('Profile saved')
  } catch (e) {
    if (!fromServer(e, ['name', 'city', 'bio'])) notify.error(e)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  try {
    await Promise.all([skills.loadCatalog(), skills.loadMine()])
  } catch (e) {
    notify.error(e)
  }
})
</script>

<template>
  <PageTitle title="My Profile" subtitle="Tell others about yourself and the skills you can teach or want to learn" />

  <Card class="mb-6">
    <template #title>About me</template>
    <template #content>
      <form @submit.prevent="save">
        <FormField label="Name" for-id="profile-name" :error="errors.name">
          <InputText id="profile-name" v-model="name" :invalid="!!errors.name" fluid />
        </FormField>
        <FormField label="City" for-id="profile-city" :error="errors.city">
          <InputText id="profile-city" v-model="city" :invalid="!!errors.city" fluid />
        </FormField>
        <FormField label="Bio" for-id="profile-bio" :error="errors.bio">
          <Textarea id="profile-bio" v-model="bio" rows="3" :invalid="!!errors.bio" fluid />
        </FormField>
        <div class="flex items-center gap-4">
          <Button type="submit" label="Save profile" icon="pi pi-save" :loading="saving" />
          <RouterLink v-if="auth.user" :to="`/users/${auth.user.id}`" class="text-primary">
            View my public profile
          </RouterLink>
        </div>
      </form>
    </template>
  </Card>

  <div class="mb-6">
    <SkillSection type="OFFERED" title="Skills I offer" hint="What you can teach others" />
  </div>
  <div class="mb-6">
    <SkillSection type="WANTED" title="Skills I want" hint="What you would like to learn" />
  </div>
  <ChangePasswordCard />
</template>
