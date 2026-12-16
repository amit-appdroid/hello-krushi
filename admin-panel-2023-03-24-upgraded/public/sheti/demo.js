// ---------------variables-----------
const tableContainer = document.getElementById('sheti-table');
const loading = document.getElementById('lottiePlayer-loading');
const nodata = document.getElementById('lottiePlayer-nodata');
const tableBody = document.getElementById('tablebody');
const previousButton = document.getElementById('previousButton');
const nextButton = document.getElementById('nextButton');

var DOC_REF = firebase.firestore().collection("Sheti");
const pageSize = 10;
let totalDocs = 0;
let pagestatus = 0;
let cachePages = [];
let pageSnapshots = [];
var updateDocumentId;
var filter_options = [];
var FILTERSQUERY = {
    district: "",
    tahsil: "",
    village: "",
    cropMainCat: "",
    crop: "",
    selectedFarmAreaUnit: "",
    date: {
        status: false,
        from: 0,
        to: 0
    }
};

const Acre_Guntha = 40.00000001;
const Acre_Hector = 0.4046856422;
const Guntha_Acre = 0.02499999999;
const Guntha_Hector = 0.01011714105;
const Hector_Acre = 2.471053815;
const Hector_Guntha = 98.84215262;
var TotalLands = 0;




// ---------- Fetch and render data ----------
async function renderShetiDocuments(direction = "initial") {
    loading.classList.remove("d-none");
    tableContainer.classList.add("d-none");
    nodata.classList.add("d-none");

    if (direction === "next") pagestatus++;
    else if (direction === "prev" && pagestatus > 0) pagestatus--;

    if (cachePages[pagestatus]) {
        renderTable(cachePages[pagestatus]);
        updatePaginationButtons();
        return;
    }

    let query = DOC_REF.orderBy("date", "desc").limit(pageSize);
    if (pagestatus > 0 && pageSnapshots[pagestatus - 1]) {
        query = query.startAfter(pageSnapshots[pagestatus - 1]);
    }

    const snap = await query.get();
    nextButton.disabled = false;

    if (snap.empty) {
        loading.classList.add("d-none");
        nodata.classList.remove("d-none");
        nextButton.disabled = true;
        return;
    }


    // ✅ 5️⃣ Resolve Userinfo for each product (important!)
    const docs = await Promise.all(
        snap.docs.map(async (doc) => {
            const userInfo = await shetiUserinfo(doc.data().userId);

            // if (FILTERSQUERY.selectedFarmAreaUnit !== '') {
            //     console.log(doc.data().farmArea)
            //     renderTotalLands(doc.data().selectedFarmAreaUnit, doc.data().farmArea);
            //     console.log("Total Counts:", TotalLands);
            // }

            return {
                ...doc.data(),
                documentid: doc.id,
                ...userInfo,
            };
        })
    );

    // const docs = snap.docs.map((doc, i) => ({
    //     sr: ++totalDocs,
    //     documentid: doc.id,
    //     ...doc.data()
    // }));

    cachePages[pagestatus] = docs;
    pageSnapshots[pagestatus] = snap.docs[snap.docs.length - 1];
    console.log(cachePages)
    renderTable(docs);
    updatePaginationButtons();
}


async function shetiUserinfo(ownerId) {
    try {
        const querySnapshot = await firebase.firestore()
            .collection("Userinfo")
            .where("userID", "==", ownerId)
            .limit(1)
            .get();

        if (!querySnapshot.empty) {
            const doc = querySnapshot.docs[0];
            return { userinfo_username: doc.data().userName, userinfo_usercontact: doc.data().userContact }; // return data + doc ID
        } else {
            return null; // no matching user
        }
    } catch (error) {
        console.error("Error fetching user info:", error);
        return null;
    }
}


// ---------- Render HTML ----------
function renderTable(docs) {
    tableBody.innerHTML = "";
    docs.forEach((doc) => {
        tableBody.innerHTML += `
               <tr id="document-${doc.documentid}" onclick="shetiInfo('${doc.documentid}')" style="cursor: pointer;" >
                   <th>${moment(doc.date.toDate()).format("DD/MM/YYYY")}</th>
                   <th>${doc.cropDateString}</th>
                   <th>${doc.userinfo_username || ''}</th>
                   <th>${doc.userinfo_usercontact || ''}</th>
                   <th>${doc.cropMainCat}</th>
                   <th>${doc.crop}</th>
                   <th>${doc.farmArea} - ${doc.selectedFarmAreaUnit}</th>
                   <th>${doc.landType}</th>
                   <th>${doc.district}</th>
                   <th>${doc.tahsil}</th>
                   <th>${doc.village}</th>
               </tr>`;
    });

    loading.classList.add("d-none");
    nodata.classList.add("d-none");
    tableContainer.classList.remove("d-none");
}


// ---------- Pagination Button Control ----------
function updatePaginationButtons() {
    previousButton.disabled = pagestatus === 0;
    nextButton.disabled = cachePages[pagestatus]?.length < pageSize;
}

// ---------- Events ----------
previousButton.addEventListener("click", () => renderShetiDocuments("prev"));
nextButton.addEventListener("click", () => renderShetiDocuments("next"));

document.addEventListener("DOMContentLoaded", async () => {
    await renderShetiDocuments()
})



// Filter Callbacks


$(function () {
    // $('#datepicker').datepicker();
    $('#E_ShowCropDate_id').datepicker();
    $('#E_ShowCropDate').datepicker();
    $('#datepicker_from').datepicker({ format: 'dd/mm/yyyy' })
    $('#datepicker_to').datepicker({ format: 'dd/mm/yyyy' })
});


$('#datepicker_from').on('change', function () {
    const from = moment($(this)[0].value, "DD/MM/YYYY").toDate()
    console.log(from);
    FILTERSQUERY.date.from = from;
})

$('#datepicker_to').on('change', function () {
    const to = moment($(this)[0].value, "DD/MM/YYYY").add(1, 'days').toDate()
    console.log(to);
    FILTERSQUERY.date.status = true;
    FILTERSQUERY.date.to = to;
    console.log(FILTERSQUERY);
})


function OpenFilter() {
    $("#FilterModal").modal("show");
    filter_vibhags();
}




// filter dropdown cotnent lists

async function filter_vibhags() {

    const docref = firebase.firestore().collection("SaatBara")
    const querySnapshot = await docref.get();

    const data = querySnapshot.docs.map((doc) => {
        return {
            name: doc.data().name,
            docid: doc.id
        }
    });

    await generate_dropdown_list(data, 'vibhag');
    await filter_pekacategory();

    const array_lands = [{ name: 'हेक्टर' }, { name: 'एकर' }, { name: 'गुंठा' }];
    await generate_dropdown_list(array_lands, 'lands');

}

async function filter_district(vibhag) {
    // console.log(vibhag)
    const vibhag_Ref = firebase.firestore().collection("SaatBara").doc(vibhag);

    const dist_Ref = await vibhag_Ref.collection("District");
    const querySnapshot = await dist_Ref.get();

    const data = querySnapshot.docs.map((doc) => {
        return {
            name: doc.data().name,
            docid: doc.id,
            selectedVibhag: vibhag
        }
    });

    generate_dropdown_list(data, 'jilla');

}

async function filter_taluka(jilla, vibhag) {
    // console.log(vibhag, jilla)
    const vibhag_Ref = firebase.firestore().collection("SaatBara").doc(vibhag).collection("District");

    const talukas_Ref = await vibhag_Ref.doc(jilla).collection("Talukas");
    const querySnapshot = await talukas_Ref.get();

    const data = querySnapshot.docs.map((doc) => {
        return {
            name: doc.data().dtname,
            docid: doc.id,
            selectedVibhag: vibhag,
            selectedDistrict: jilla
        }
    });

    generate_dropdown_list(data, 'thaluka');

}

async function filter_villages(taluka, jilla, vibhag) {
    // console.log(taluka, jilla, vibhag);
    const vibhag_Ref = firebase.firestore().collection("SaatBara").doc(vibhag).collection("District").doc(jilla).collection("Talukas");

    const talukas_Ref = await vibhag_Ref.doc(taluka).collection("Villages");
    const querySnapshot = await talukas_Ref.get();

    const data = querySnapshot.docs.map((doc) => {
        return {
            name: doc.data().village_name,
            docid: doc.id,
            selectedVibhag: vibhag,
            selectedDistrict: jilla
        }
    });
    generate_dropdown_list(data, 'gaav');
}

async function filter_pekacategory() {

    var docRef = firebase.firestore().collection("ShetiPik");
    const querySnapshot = await docRef.get();
    const data = querySnapshot.docs.map((doc) => {
        return {
            docid: doc.id,
            name: doc.data().mainCatName
        }
    })
    generate_dropdown_list(data, 'category');
}

async function filter_peka(id) {
    // console.log(id);
    var docRef = firebase.firestore().collection("ShetiPik").doc(id).collection("SubCat");
    const querySnapshot = await docRef.get();
    const data = querySnapshot.docs.map((doc) => {
        return {
            docid: doc.id,
            name: doc.data().pikName
        }
    })
    generate_dropdown_list(data, 'peka');
}


// filter fetching

function generate_dropdown_list(document_lists, dropdownName) {
    const cotnents = document_lists.map(
        (data) => `<input type="button" class="dropdown-item" data-id="${data.docid}" data-did="${data.selectedVibhag}" data-tid="${data.selectedDistrict}"  value="${data.name}"/>`
    );
    $(`#menuItems-${dropdownName}`).html(cotnents.join("")); // Initial render

    // Dropdown item click
    $(`#menuItems-${dropdownName}`).off('click').on('click', '.dropdown-item', function (e) {
        const value = e.target.value;
        const selectedPath = e.target.dataset;
        $(`#dropdown-filter-${dropdownName}`).text(value);
        $(`#dropdown-filter-${dropdownName}`).dropdown('toggle');
        if (dropdownName === 'vibhag') {
            filter_district(selectedPath.id);
            FILTERSQUERY.district = '';
            FILTERSQUERY.tahsil = '';
            FILTERSQUERY.village = '';
            // FILTERSQUERY.district = value;
            document.getElementById("dropdown-filter-jilla").disabled = false;
            document.getElementById("dropdown-filter-jilla").innerHTML = 'जिल्हा';
            document.getElementById("dropdown-filter-thaluka").disabled = true;
            document.getElementById("dropdown-filter-thaluka").innerHTML = 'तालुका';
            document.getElementById("dropdown-filter-gaav").disabled = true;
            document.getElementById("dropdown-filter-gaav").innerHTML = 'गाव';

        } else if (dropdownName === 'jilla') {
            FILTERSQUERY.district = value;
            FILTERSQUERY.tahsil = '';
            FILTERSQUERY.village = '';
            filter_taluka(selectedPath.id, selectedPath.did);
            document.getElementById("dropdown-filter-thaluka").disabled = false;
            document.getElementById("dropdown-filter-thaluka").innerHTML = 'तालुका';
            document.getElementById("dropdown-filter-gaav").disabled = true;
            document.getElementById("dropdown-filter-gaav").innerHTML = 'गाव';
        } else if (dropdownName === 'thaluka') {
            FILTERSQUERY.tahsil = value;
            FILTERSQUERY.village = '';
            filter_villages(selectedPath.id, selectedPath.tid, selectedPath.did);
            document.getElementById("dropdown-filter-gaav").disabled = false;
            document.getElementById("dropdown-filter-gaav").innerHTML = 'गाव';
        } else if (dropdownName === 'gaav') {
            FILTERSQUERY.village = value;
        } else if (dropdownName === 'category') {
            FILTERSQUERY.cropMainCat = value;
            FILTERSQUERY.crop = '';
            filter_peka(selectedPath.id);
            document.getElementById("dropdown-filter-peka").disabled = false;
            document.getElementById("dropdown-filter-peka").innerHTML = 'पीक';
        } else if (dropdownName === 'peka') {
            FILTERSQUERY.crop = value;
        } else if (dropdownName === 'lands') {
            FILTERSQUERY.selectedFarmAreaUnit = value;
        }

    });

    // Search input filtering
    $(`#search-${dropdownName}`).off('input').on('input', function (e) {
        const searchTerm = e.target.value.toLowerCase();
        const filtered = document_lists.filter(name =>
            name.toLowerCase().includes(searchTerm)
        );
        const filteredHTML = filtered.map(data =>
            `<input type="button" class="dropdown-item" data-id="${data.docid}" data-sid="${data.selectedVibhag}" value="${data.name}"/>`
        );
        $(`#menuItems-${dropdownName}`).html(filteredHTML.join(''));
    });
}


// After filter informations

async function ApplyToFilter() {
    try {
        DOC_REF = firebase.firestore().collection("Sheti");

        Object.entries(FILTERSQUERY).forEach(([key, value]) => {
            if (!value) return;
            if (key === "date" && value.status === true) {
                if (value.from && value.to) {
                    DOC_REF = DOC_REF
                        .where("date", ">=", value.from)
                        .where("date", "<=", value.to);
                }
            } else {
                if (typeof value === "string" && value.trim() !== "") {
                    DOC_REF = DOC_REF.where(key, "==", value.trim());
                }
            }
            document.getElementById("ResetFilterInModal").classList.remove("d-none");
        });

        totalDocs = 0;
        pagestatus = 0;
        cachePages = [];
        pageSnapshots = [];
        await renderShetiDocuments();

    } catch (error) {
        console.error("Error applying filters:", error);
    }
}


async function ResetFilter() {
    FILTERSQUERY = {
        district: "",
        tahsil: "",
        village: "",
        cropMainCat: "",
        crop: "",
        selectedFarmAreaUnit: "",
        date: {
            status: false,
            from: 0,
            to: 0
        }
    };


    DOC_REF = firebase.firestore().collection("Sheti");

    totalDocs = 0;
    pagestatus = 0;
    cachePages = [];
    pageSnapshots = [];
    await renderShetiDocuments();
    document.getElementById("ResetFilterInModal").classList.add("d-none");
    document.getElementById("dropdown-filter-vibhag").innerHTML = 'विभाग';
    document.getElementById("dropdown-filter-jilla").innerHTML = 'जिल्हा';
    document.getElementById("dropdown-filter-thaluka").innerHTML = 'तालुका';
    document.getElementById("dropdown-filter-gaav").innerHTML = 'गाव';
    document.getElementById("dropdown-filter-category").innerHTML = 'पीक Category';
    document.getElementById("dropdown-filter-peka").innerHTML = 'पीक';
    document.getElementById("dropdown-filter-lands").innerHTML = 'Total Land';

}





// show documents 

async function shetiInfo(id) {
    try {
        // ✅ Show modal
        $("#ShetiInfo_Modal").modal("show");

        // ✅ Elements to show and hide
        const showFields = [
            "CropName_other", "CropCategory_other", "ShowCropDate_other",
            "FarmArea_other", "Village_other", "Taluka_other",
            "District_other", "Landtype_other", "Unit_other"
        ];

        const hideFields = [
            "exampleFormControlLable_Edit_Sheti_Info",
            "exampleFormControlFile1_Edit_Sheti_Info",
            "E_CropName", "E_CropCategory", "E_ShowCropDate", "E_FarmArea",
            "E_Village", "E_Taluka", "E_District", "E_Landtype", "E_Unit"
        ];

        // ✅ Helper to update display
        const setDisplay = (ids, display) => ids.forEach(id => {
            const el = document.getElementById(id);
            if (el) el.style.display = display;
        });

        setDisplay(showFields, "");      // Show readonly fields
        setDisplay(hideFields, "none");  // Hide editable fields

        // ✅ Fetch document
        const docRef = firebase.firestore().collection("Sheti").doc(id);
        const docSnap = await docRef.get();

        if (!docSnap.exists) {
            console.warn("No Sheti document found for ID:", id);
            return;
        }

        const data = docSnap.data();
        console.log("Fetched Sheti Data:", data);

        // ✅ Safely set values if available
        const safeSet = (id, value, isImage = false) => {
            const el = document.getElementById(id);
            if (!el) return;
            if (isImage) el.src = value || "";
            else el.value = value ?? "";
        };

        safeSet("CropImg_other", data.pikImage, true);
        safeSet("CropName_other", data.crop);
        safeSet("CropCategory_other", data.cropMainCat);
        safeSet("ShowCropDate_other", data.cropDateString);
        safeSet("FarmArea_other", data.farmArea);
        safeSet("Village_other", data.village);
        safeSet("Taluka_other", data.tahsil);
        safeSet("District_other", data.district);
        safeSet("Landtype_other", data.landType);
        safeSet("Unit_other", data.selectedFarmAreaUnit);

    } catch (error) {
        console.error("Error loading Sheti info:", error);
    }
}


function renderTotalLands(selectedFarmAreaUnit, farmArea) {
    if (FILTERSQUERY.selectedFarmAreaUnit === "एकर") {
        if (selectedFarmAreaUnit === 'हेक्टर') {
            TotalLands = TotalLands + (farmArea * Hector_Acre)
            console.log(`${farmArea} * ${Hector_Acre} "==" ${sum} `)
        }
        else if (selectedFarmAreaUnit === 'गुंठा') {
            TotalLands = TotalLands + (farmArea * Guntha_Acre)
        }
        else {
            TotalLands = TotalLands + farmArea
        }
    }
    else if (FILTERSQUERY.selectedFarmAreaUnit === "हेक्टर") {
        if (selectedFarmAreaUnit === 'एकर') {
            TotalLands = TotalLands + (farmArea * Acre_Hector)
        }
        else if (selectedFarmAreaUnit === 'गुंठा') {
            TotalLands = TotalLands + (farmArea * Guntha_Hector)
        }
        else {
            TotalLands = TotalLands + farmArea
        }
    }
    else if (FILTERSQUERY.selectedFarmAreaUnit === "गुंठा") {
        if (selectedFarmAreaUnit === 'एकर') {
            TotalLands = TotalLands + (farmArea * Acre_Guntha)
        }
        else if (selectedFarmAreaUnit === 'हेक्टर') {
            TotalLands = TotalLands + (farmArea * Hector_Guntha)
        }
        else {
            TotalLands = TotalLands + farmArea
        }
    }
}
