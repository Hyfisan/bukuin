
const form = document.getElementById("formPengajuan");
const selectedBooks = document.getElementById("selectedBooks");
const modal = document.getElementById("bookModal");
const modalList = document.getElementById("modalBookList");

const initialQuota = Number(
    form.dataset.sisaKuota || 4
);

let daftarBuku = [];
let bukuDipilih = [];
let sudahMemuatBuku = false;

// Membaca pilihan awal dari Thymeleaf
document.querySelectorAll(".book-item").forEach(item => {
    bukuDipilih.push(Number(item.dataset.id));
});


// MEMBUKA POPUP
async function bukaPopup() {

    modal.classList.add("show");

    if (!sudahMemuatBuku) {
        await ambilDaftarBuku();
    }

    renderPopup();
}

// MENGAMBIL DATA DARI POSTGRESQL MELALUI SPRING BOOT
async function ambilDaftarBuku() {

    modalList.textContent = "Memuat daftar buku...";

    try {

        const response = await fetch("/api/buku/tersedia");

        if (!response.ok) {
            throw new Error("Gagal mengambil data buku");
        }

        daftarBuku = await response.json();
        sudahMemuatBuku = true;

        renderPopup();

    } catch (error) {

        modalList.textContent =
            "Terjadi kesalahan saat mengambil data buku.";

        console.error(error);
    }
}


// MENAMPILKAN CARD BUKU
function renderPopup() {

    modalList.replaceChildren();

    const keyword = document
        .getElementById("searchBook")
        .value.toLowerCase();

    const hasil = daftarBuku.filter(buku => {

        const cocok =
            buku.judul.toLowerCase().includes(keyword) ||
            buku.penulis.toLowerCase().includes(keyword);

        return cocok;
    });

    if (hasil.length === 0) {

        modalList.textContent = "Buku tidak ditemukan.";
        return;
    }

    hasil.forEach(buku => {

        const sudahDipilih =
            bukuDipilih.includes(Number(buku.id_buku));

        const card = document.createElement("div");
        card.className = "modal-book";

        const image = document.createElement("img");
        image.src = buku.cover_url || "/images/no-cover.png";
        image.alt = buku.judul;

        const info = document.createElement("div");
        info.className = "modal-book-info";

        const title = document.createElement("h3");
        title.textContent = buku.judul;

        const author = document.createElement("p");
        author.textContent =
            `${buku.penulis} · ${buku.kategori}`;

        const stock = document.createElement("div");
        stock.className = "modal-stock";
        stock.textContent =
            `Tersedia (${buku.stok_tersedia})`;

        const button = document.createElement("button");

        if (sudahDipilih) {

            button.textContent = "✓ Ditambahkan";
            button.className = "added";
            button.disabled = true;

        } else {

            button.textContent = "+ Tambahkan";

            button.addEventListener("click", () => {
                tambahBuku(buku.id_buku);
            });
        }

        info.append(title, author, stock, button);
        card.append(image, info);

        modalList.append(card);
    });

    updateJumlahPilihan();
}


// MENAMBAHKAN BUKU
function tambahBuku(id) {

    if (bukuDipilih.includes(Number(id))) {
        return;
    }

    if (bukuDipilih.length >= initialQuota) {
        alert("Kuota peminjaman sudah penuh.");
        return;
    }

    bukuDipilih.push(Number(id));

    renderBukuTerpilih();
    renderPopup();
}


// MENGHAPUS BUKU
function hapusBuku(button) {

    const item = button.closest(".book-item");
    const id = Number(item.dataset.id);

    bukuDipilih = bukuDipilih.filter(
        bukuId => bukuId !== id
    );

    renderBukuTerpilih();
    renderPopup();
}

// Simpan data buku awal dari halaman Thymeleaf
document.querySelectorAll(".book-item").forEach(item => {

    const id = Number(item.dataset.id);

    const cover = item.querySelector(".book-cover");
    const title = item.querySelector(".book-info h3");
    const author = item.querySelector(".book-info p");
    const stock = item.querySelector(".availability");

    const stok = Number(
        stock.textContent.match(/\d+/)?.[0] || 0
    );

    daftarBuku.push({
        id_buku: id,
        judul: title.textContent.trim(),
        penulis: author.textContent.trim(),
        kategori: "",
        cover_url: cover.src,
        stok_tersedia: stok
    });
});


// RENDER ULANG DAFTAR PILIHAN
function renderBukuTerpilih() {

    selectedBooks.replaceChildren();

    if (bukuDipilih.length === 0) {

        const empty = document.createElement("div");
        empty.className = "empty-state";
        empty.textContent = "Belum ada buku yang dipilih.";

        selectedBooks.append(empty);
    }

    bukuDipilih.forEach(id => {

        const buku = daftarBuku.find(
            item => Number(item.id_buku) === id
        );

        if (!buku) return;

        const item = document.createElement("div");
        item.className = "book-item";
        item.dataset.id = id;

        const image = document.createElement("img");
        image.className = "book-cover";
        image.src = buku.cover_url || "/images/no-cover.png";
        image.alt = buku.judul;

        const info = document.createElement("div");
        info.className = "book-info";

        const title = document.createElement("h3");
        title.textContent = buku.judul;

        const author = document.createElement("p");
        author.textContent = buku.penulis;

        const availability = document.createElement("span");
        availability.className = "availability";
        availability.textContent =
            `✓ Tersedia (${buku.stok_tersedia})`;

        info.append(title, author, availability);

        const remove = document.createElement("button");
        remove.type = "button";
        remove.className = "remove-book";
        remove.textContent = "♧ Hapus";

        remove.addEventListener("click", () => {
            hapusBuku(remove);
        });

        const hidden = document.createElement("input");
        hidden.type = "hidden";
        hidden.name = "ids";
        hidden.value = id;

        item.append(image, info, remove, hidden);

        selectedBooks.append(item);
    });

    updateJumlahPilihan();
}


// UPDATE RINGKASAN
function updateJumlahPilihan() {

    const jumlah = bukuDipilih.length;

    document.getElementById("jumlahBuku")
        .textContent = jumlah;

    document.getElementById("selectedCount")
        .textContent = `${jumlah} buku dipilih`;

    const sisa = Math.max(0, initialQuota - jumlah);

    document.getElementById("sisaKuota")
        .textContent = `${sisa} buku`;

    document.getElementById("submitButton").disabled =
        jumlah === 0 || jumlah > initialQuota;
}


// PENCARIAN BUKU
function filterBuku() {
    renderPopup();
}


// MENUTUP POPUP
function tutupPopup() {
    modal.classList.remove("show");
    document.getElementById("searchBook").value = "";
    renderPopup();
}


// MENUTUP POPUP SAAT KLIK DI LUAR CARD
modal.addEventListener("click", function(event) {

    if (event.target === modal) {
        tutupPopup();
    }
});


// INISIALISASI
updateJumlahPilihan();
