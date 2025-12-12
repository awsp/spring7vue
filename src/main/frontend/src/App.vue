<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {apiClient} from './api/client'
import type {components} from '@/api/schema';

type Book = components['schemas']['TheBook'];

const fooData = ref<string>();
const barData = ref<string[]>();
const booksData = ref<Book[]>();

async function fetchFoo() {
  const {data} = await apiClient.GET('/foo')
  fooData.value = data  // ✨ data is typed as string | undefined
}

async function fetchBar() {
  const {data} = await apiClient.GET('/foo/bar');
  barData.value = data;
}

async function fetchBooks() {
  const {data} = await apiClient.GET('/foo/books');
  booksData.value = data;
}

onMounted(() => {
  fetchFoo()
  fetchBar();
})
</script>

<template>
  <div>
    <h1>API Response: {{ fooData }}</h1>
    <button @click="fetchFoo">Refresh</button>
  </div>
</template>
