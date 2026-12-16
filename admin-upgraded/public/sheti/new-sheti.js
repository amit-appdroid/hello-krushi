// ---------------variables-----------
const tableContainer = document.getElementById('sheti-table');
const loading = document.getElementById('lottiePlayer-loading'); 
const tableBody = document.getElementById('tablebody');
const previousButton = document.getElementById('previousButton');
const nextButton = document.getElementById('nextButton');

var DOC_REF = firebase.firestore().collection("PaymentHistroy");
const pageSize = 50;
let totalDocs = 0;
let pagestatus = 0;
let cachePages = [];
let pageSnapshots = [];
var updateDocumentId;
var filter_Machines = [];
var FILTERSQUERY = {
    machineId: '',
    keywords: '',
    paymentMode: "",
    date: {
        status: true,
        from: 0,
        to: 0
    }
}

// ---------- Fetch and render data ----------
async function renderMachineDocuments(QUERY, direction = "initial") {
    console.log(totalDocs);
    loading.classList.remove("d-none");
    tableContainer.classList.add("d-none");
    nodata.classList.add("d-none");
    // nodataMessage.classList.add("d-none");

    if (direction === "next") pagestatus++;
    else if (direction === "prev" && pagestatus > 0) pagestatus--;

    if (cachePages[pagestatus]) {
        renderTable(cachePages[pagestatus]);
        updatePaginationButtons();
        return;
    }

    let query = QUERY.orderBy("date", "desc").limit(pageSize);
    if (pagestatus > 0 && pageSnapshots[pagestatus - 1]) {
        query = query.startAfter(pageSnapshots[pagestatus - 1]);
    }

    const snap = await query.get();
    nextButton.disabled = false;

    if (snap.empty) {
        loading.classList.add("d-none");
        nodata.classList.remove("d-none");
        // nodataMessage.classList.remove("d-none");
        nextButton.disabled = true;
        return;
    }

    const docs = snap.docs.map((doc, i) => ({
        sr: ++totalDocs,
        documentid: doc.id,
        ...doc.data()
    }));

    cachePages[pagestatus] = docs;
    pageSnapshots[pagestatus] = snap.docs[snap.docs.length - 1];
    console.log(cachePages)
    renderTable(docs);
    updatePaginationButtons();
}

// ---------- Render HTML ----------
function renderTable(docs) {
    console.log(docs)
    tableBody.innerHTML = "";
    docs.forEach(doc => {
        tableBody.innerHTML += `
               <tr id="document-${doc.documentid}">
                   <td>${doc.sr}</td>
                   <td id="${doc.documentid}-name" >${doc.machineId || ''}</td>
                   <td id="${doc.documentid}-usname" >${doc.name || ''}</td> 
                   <td id="${doc.documentid}-uscontact" >${doc.phone || ''}</td> 
                   <td id="${doc.documentid}-mode" >${doc.paymentMode || ''}</td> 
                   ${!doc.state ?
                `<td id="${doc.documentid}-price" >${doc.currency} ${doc.amount / 100 || '0'}.00</td>` :
                `<td id="${doc.documentid}" >INR ${doc?.amount ? doc.amount / 100 : '10'}.00</td>`
            }
                   <td id="${doc.documentid}-status" >${doc?.dispatch === "T" ? "Dispatched": "Not Dispatched" }</td> 
                   <td>
                       <button class="btn btn-primary d-none btn-sm m-1 shadow-none" onclick="editMachines('${doc.documentid}')">
                            <i class="fas fa-pen"></i>
                       </button>
                       <button class="btn btn-danger btn-sm m-1 shadow-none" onclick="deleteMachines('${doc.documentid}')">
                            <i class="fas fa-trash"></i>
                       </button>
                   </td>
               </tr>`;
    });

    loading.classList.add("d-none");
    tableContainer.classList.remove("d-none");
}


// ---------- Pagination Button Control ----------
function updatePaginationButtons() {
    previousButton.disabled = pagestatus === 0;
    nextButton.disabled = cachePages[pagestatus]?.length < pageSize;
}

// ---------- Events ----------
previousButton.addEventListener("click", () => renderMachineDocuments(DOC_REF, "prev"));
nextButton.addEventListener("click", () => renderMachineDocuments(DOC_REF, "next"));