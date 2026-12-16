var NoProduct = document.getElementById("NoProduct");
var userproductsList = document.getElementById("userproductsList");
var LoadMoreButton = document.getElementById("LoadMoreButton");
var keyword = document.getElementById("update-product-keyword");
var moreProduct = document.getElementById("more-products");

var temp_documents = [];
var orginal_documents = [];
var pageSnapshots = [];
var lastVisible = null;
var pagestatus = 0;
var pageSize = 4;
var QUERY_PRODUCTS = firebase.firestore().collection("ECommerce");
var FILTERSQUERY = {
    district: "",
    tahsil: "",
    village: "",
    category: "",
};
var tags = [], sptags = [], tagsKey = [];

var landUnits = ["", "गुंठा", "बिघा", "एकर", "हेक्टर", "चौरस फूट"];
var शेतमाल = ["", "kg", "ml", "क्विंटल", "टन", "बॅग", "बोनी", "पीस"];
var अवजारे_व_वाहने = ["", "KG", "ML", "बॅग", "पीस"];
var भाडेतत्वावर_सेवा = ["", "भाडे कशानुसार घेता.?(तास/गुंठा/एकर/दिवस)", "तास", "दिवस", "गुंठा", "एकर", "हेक्टर"];
var बी_बियाणे_खरेदी_विक्री = ["", "KG", "बॅग"];
var रोपवाटीका = ["", "युनिट", "नग", "पिशवी", "ट्रे"];
var खते = ["", "युनिट", "Kg", "टन", "ट्रॉली"];
var Crop_Category = ["शेतमाल", "खत दुकान / कृषी सेवा केंद्र", "भाडेतत्वावर सेवा", "रोपवाटीका", "खते", "अवजारे व वाहने", "जमीन खरेदी विक्री", "पशू खरेदी विक्री", "बी-बियाणे खरेदी विक्री", "शेतीपूरक व्यवसाय", "कृषी पर्यटन केंद्र", "मजूर/कामगार/चिटबाॅय", "प्लंबर/वायरमन", "पशू चिकित्सक", "पोल्ट्री फार्म", "शेळी/मेंढीपालन", "दुग्धव्यवसाय", "शेतीविषयक सेवा", "कृषी प्रक्रीया उद्योग", "इतर व्यवसाय"];



async function renderPoductLists(direction) {
    // Show loader and hide content while fetching
    LoadMoreButton.classList.add("d-none");
    moreProduct.disabled = true;
    console.log(direction)
    if (direction === "next") { pagestatus++ } else { userproductsList.classList.add("d-none"); NoProduct.classList.remove("d-none"); };

    try {
        // ✅ 1️⃣ Use cached page if already fetched
        if (temp_documents[pagestatus]) {
            fetchRecords(temp_documents[pagestatus]);
            updatePaginationButtons();
            return;
        }

        // ✅ 2️⃣ Base query
        let query = QUERY_PRODUCTS.orderBy("date", "desc").limit(pageSize);

        // ✅ 3️⃣ Add pagination cursor if not on first page
        if (pagestatus > 0 && pageSnapshots[pagestatus - 1]) {
            query = query.startAfter(pageSnapshots[pagestatus - 1]);
        }

        // ✅ 4️⃣ Fetch product documents
        const snap = await query.get();
        LoadMoreButton.disabled = false;

        if (snap.empty) {
            NoProduct.classList.remove("d-none");
            moreProduct.disabled = true;
            LoadMoreButton.disabled = true;
            return;
        }

        // ✅ 5️⃣ Resolve Userinfo for each product (important!)
        const docs = await Promise.all(
            snap.docs.map(async (doc) => {
                const userInfo = await ecommerceUserinfo(doc.data().ownerId);
                return {
                    ...doc.data(),
                    documentid: doc.id,
                    userInfo: userInfo || {}, // safe fallback
                };
            })
        );

        // ✅ 6️⃣ Cache results for future navigation
        temp_documents[pagestatus] = docs;
        pageSnapshots[pagestatus] = snap.docs[snap.docs.length - 1];
        console.log(docs);

        // ✅ 7️⃣ Render products
        fetchRecords(docs);
        updatePaginationButtons();

    } catch (error) {
        console.error("Error rendering product list:", error);
    }
}

async function ecommerceUserinfo(ownerId) {
    try {
        const querySnapshot = await firebase.firestore()
            .collection("Userinfo")
            .where("userID", "==", ownerId)
            .limit(1)
            .get();

        if (!querySnapshot.empty) {
            const doc = querySnapshot.docs[0];
            return { userName: doc.data().userName, userContact: doc.data().userContact }; // return data + doc ID
        } else {
            return null; // no matching user
        }
    } catch (error) {
        console.error("Error fetching user info:", error);
        return null;
    }
}

async function GetMoreproduct() {
    document.getElementById("more-products").disabled = true;
    document.getElementById("more-products").innerHTML = `<i class="fas fa-spinner fa-spin"></i>`;

    await renderPoductLists("next");
}

function updatePaginationButtons() {
    LoadMoreButton.disabled = temp_documents[pagestatus]?.length < pageSize;
}

function fetchRecords(documents) {

    documents.forEach((doc) => {
        const {
            title,
            category,
            contactPersonName,
            date,
            documentid,
            image,
            state,
            district,
            tahsil,
            userInfo,
            village,
            userProfilePic
        } = doc;

        const DATE = moment(date.toDate()).format("LL");

        var profile_pic;
        var english = /^[A-Za-z0-9]*$/;

        if (!userProfilePic) {

            if (english.test(userInfo.userName.charAt(0)) == true) {
                var username = (userInfo.userName.match(/[a-zA-Z]/) || []).pop().toLowerCase();
                profile_pic = profileName(username);
            }
            else {
                profile_pic = "../img/person.svg";
            }
        }
        else {
            profile_pic = userProfilePic

        }

        $("#userproductsList").append(`
  <div id="${documentid}" class="col-12 col-sm-6 col-md-6 col-lg-4  mb-3">
    <div class="card shadow-sm border-0 h-100">
      <div class="position-relative card-img-container">
        <img src="${image}" class="card-img rounded-0" alt="${title}" onerror="this.onerror=null; this.src='../img/logo.png';" />
 
        <div class="profile-title">
          <img src="${profile_pic || '../img/person.svg'}" 
               class="rounded-circle border border-light me-2 profile-img" 
               alt="Profile" />
          <div class="title">${contactPersonName}</div>
        </div>
        <div class="category-badge">
          <span class="badge bg-danger text-white rounded-2 shadow px-3 py-2">
            ${category}
          </span>
        </div>
      </div>

      <div class="card-body">
        <div class="info-list">
          <div class="info-row"><strong>District:</strong><span>${district}</span></div>
          <div class="info-row"><strong>Taluka:</strong><span>${tahsil}</span></div>
          <div class="info-row"><strong>Village:</strong><span>${village}</span></div>
        </div>
          <div class="fa-12"><span>${DATE}</span></div>
      </div>
      <div class="card-footer bg-transparent border-0 d-flex justify-content-between">
    <button 
        class="btn btn-info btn-icon-split shadow-none btn-sm"
        id="${documentid}"
        onclick="openProductInfo(this.id, '${profile_pic}', '${userInfo.userName}', '${userInfo.userContact}')">
        <span class="icon text-white-50">
            <i class="fas fa-info-circle"></i>
        </span>
        <span class="text text-white">View</span>
    </button>

    <button 
        class="btn btn-danger btn-icon-split shadow-none btn-sm"
        id="${documentid}"
        onclick="deleteproduct(this.id)">
        <span class="icon text-white-50">
            <i class="fas fa-trash"></i>
        </span>
        <span class="text text-white">Remove</span>
    </button>
</div>
    </div>
  </div>
`);
    });

    NoProduct.classList.add("d-none");
    userproductsList.classList.remove("d-none");
    moreProduct.disabled = false;
    document.getElementById("more-products").innerHTML = `Load More`;
}

document.addEventListener("DOMContentLoaded", async () => {
    userproductsList.innerHTML = "";
    await renderPoductLists();
})

function profileName(name) {

    switch (name.charAt(0).toLowerCase()) {
        case 'a': return "../img/a.svg";

        case 'b': return "../img/b.svg";

        case 'c': return "../img/c.svg";

        case 'd': return "../img/d.svg";

        case 'e': return "../img/e.svg";

        case 'f': return "../img/f.svg";

        case 'g': return "../img/g.svg";

        case 'h': return "../img/h.svg";

        case 'i': return "../img/i.svg";

        case 'j': return "../img/j.svg";

        case 'k': return "../img/k.svg";

        case 'l': return "../img/l.svg";

        case 'm': return "../img/m.svg";

        case 'n': return "../img/n.svg";

        case 'o': return "../img/o.svg";

        case 'p': return "../img/p.svg";

        case 'q': return "../img/q.svg";

        case 'r': return "../img/r.svg";

        case 's': return "../img/s.svg";

        case 't': return "../img/t.svg";

        case 'u': return "../img/u.svg";

        case 'v': return "../img/v.svg";

        case 'w': return "../img/w.svg";

        case 'x': return "../img/x.svg";

        case 'y': return "../img/y.svg";

        case 'z': return "../img/z.svg";

    }

}

function deleteproduct(id) {
    console.log(id)
}

function readURL(input) {
    if (input.files && input.files[0]) {
        var reader = new FileReader();
        reader.onload = function (e) {
            $('#update-product-image')
                .attr('src', e.target.result)
        };
        reader.readAsDataURL(input.files[0]);
    }
}

function renderUnits(value) {
    if (value == "शेतमाल") {

        शेतमाल.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })
    } else if (value == "अवजारे व वाहने") {
        // alert("अवजारे व वाहने")

        अवजारे_व_वाहने.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })

    } else if (value == "भाडेतत्वावर सेवा") {
        भाडेतत्वावर_सेवा.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })
    } else if (value == "बी-बियाणे खरेदी विक्री") {
        बी_बियाणे_खरेदी_विक्री.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })
    } else if (value == "रोपवाटीका") {
        रोपवाटीका.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })
    } else if (value == "खते") {
        खते.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })
    } else if (value == "जमीन खरेदी विक्री") {
        landUnits.forEach((e) => {
            var Category = $(`<option >${e}</option>`);
            Category.appendTo('#update-product-quantity');
        })
    }
}

async function openProductInfo(id, userProfile, UserName, contact) {
    $('#viewProductModelPost').modal("show");
    tags = []
    tagsKey = [];

    $("#update-product-category").html(`<option value="">-- Choose Category --</option>`);
    Crop_Category.forEach((value) => {
        $("#update-product-category").append(`
            <option value="${value}">${value}</option>    
        `);
    });

    $("#update-product-category").on("change", (e) => {
        renderUnits(e.target.value);
    })

    var docRef = firebase.firestore().collection("ECommerce").doc(id);
    const doc = await docRef.get()
    if (!doc.exists) {
        console.log("No such document!");
        return;
    }

    console.log(doc.data());
    document.getElementById('verificationINPUT').checked = doc.data().verified ? doc.data().verified : false;
    document.getElementById("update-product-title").innerText = doc.data().title;
    document.getElementById("update-product-image").src = doc.data().image;
    document.getElementById("update-product-category").value = doc.data().category;

    if (doc.data().keysToShow !== undefined) {
        doc.data().keysToShow.forEach((e) => {
            // tags.push(e);
            addTags(e);
        })
    } else if (doc.data().title) {
        [doc.data().title].forEach((e) => {
            // tags.push(e);
            addTags(e);
        })
    }
    renderUnits(doc.data().category);
    document.getElementById("update-product-description").value = doc.data().description;
    document.getElementById("update-product-quantity-value").value = doc.data().quantity;
    document.querySelector(".unit_value").innerText = `( ${doc.data().unit} )`;
    document.getElementById("update-product-quantity").value = doc.data().unit;
    document.getElementById("update-product-price").value = doc.data().price;
    document.getElementById("update-product-discountprice").value = doc.data().discountPrice;
    document.getElementById("update-product-discount-percent").value = doc.data().discount;
    document.getElementById("update-product-district").value = doc.data().district;
    document.getElementById("update-product-taluka").value = doc.data().taluka;
    document.getElementById("update-product-village").value = doc.data().village;



    document.getElementById("product-user-photo").src = userProfile;
    document.getElementById("product-user-name").innerText = UserName;
    document.getElementById("product-owner-contact").innerText = contact;

    // if (doc.data().keysToShow !== undefined) {
    //     doc.data().keysToShow.forEach((e) => {
    //         tags.push(e);
    //         createKeywords(e);
    //     })
    // }
    $('#viewProductModelPost').modal();
}


// search keywords


keyword.addEventListener("keyup", function (event) {
    //console.log(event);
    if (event.keyCode === 13) {
        if (keyword.value == "" || keyword.value == " ") {
            swal("Keyword Not be Blank");
            keyword.value = "";
        }
        else {
            //let str = (keyword.value).replaceAll(" ","");
            addTags((keyword.value).toLowerCase());
            keyword.value = "";
        }
    }
})

function addTags(val) {
    var par = document.getElementById('tagContainer');
    var tag = document.createElement('span');
    tag.setAttribute('id', val);
    tag.classList.add('badge', 'badge-pill', 'badge-primary', 'position-relative', 'mx-1', 'py-1', 'px-3');
    tag.innerHTML = val + ' <span class="closetag" onclick="removeTags(this)">&times;</span>';
    par.appendChild(tag);
    tags.push(val);
    createKeywords(val);
    //console.log(tags,tagsKey);
}
//<span id="vivek" class="badge badge-pill badge-primary">vivek <span class="closetag" onclick="removeTags(this)">×</span></span>
function createKeywords(name) {
    const arrName = [];
    let curName = '';
    name.split('').forEach(letter => {
        curName += letter;
        arrName.push(curName.trim());
    });
    tagsKey = tagsKey.concat(arrName);
    console.log("tagsKey", tags)

}

function removeTags(ele) {
    tagsKey = [];
    let tname = ele.parentElement.id;
    let i = tags.indexOf(tname);
    tags.splice(i, 1);

    for (var k = 0; k < tags.length; k++) {
        createKeywords(tags[k]);
    }

    ele.parentElement.remove();
    //console.log(tags,tagsKey);
}

function removeAllTags() {
    var tagbody = document.getElementById('tagContainer');
    while (tagbody.firstChild) {
        tagbody.removeChild(tagbody.firstChild);
    }
    //another 
    var sptagbody = document.getElementById('sptagContainer');
    while (sptagbody.firstChild) {
        sptagbody.removeChild(sptagbody.firstChild);
    }
}



// filters

function productFilter() {
    $("#FilterModal").modal("show");
    filter_vibhags();
}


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

    const data = [
        { name: "शेतमाल" },
        { name: "खत दुकान / कृषी सेवा केंद्र" },
        { name: "भाडेतत्वावर सेवा" },
        { name: "खते" },
        { name: "अवजारे व वाहने" },
        { name: "जमीन खरेदी विक्री" },
        { name: "पशू खरेदी विक्री" },
        { name: "बी-बियाणे खरेदी विक्री" },
        { name: "शेतीपूरक व्यवसाय" },
        { name: "कृषी पर्यटन केंद्र" },
        { name: "मजूर/कामगार/चिटबाॅय" },
        { name: "प्लंबर/वायरमन" },
        { name: "पशू चिकित्सक" },
        { name: "पोल्ट्री फार्म" },
        { name: "शेळी/मेंढीपालन" },
        { name: "दुग्धव्यवसाय" },
        { name: "शेतीविषयक सेवा" },
        { name: "कृषी प्रक्रीया उद्योग" },
        { name: "इतर व्यवसाय" }
    ]
    generate_dropdown_list(data, 'category');
}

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
            FILTERSQUERY.category = value;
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

// 🔎 Apply Filters
async function ApplyToFilter() {
    try {
        // Start with base collection
        let query = firebase.firestore().collection("ECommerce");

        // Track if we actually applied a filter
        let hasFilters = false;

        // Build Firestore query safely
        Object.entries(FILTERSQUERY).forEach(([key, value]) => {
            console.log(typeof value === "string", value.trim() !== "")
            if (typeof value === "string" && value.trim() !== "") {
                query = query.where(key, "==", value.trim());
                hasFilters = true;
            }
        });

        console.log(hasFilters)
        // Show reset button if any filter is applied
        const resetBtn = document.getElementById("ResetFilterInModal");
        if (hasFilters) resetBtn.classList.remove("d-none");
        else resetBtn.classList.add("d-none");

        // Store query for pagination
        QUERY_PRODUCTS = query;

        // Reset pagination + UI

        temp_documents = [];
        orginal_documents = [];
        pageSnapshots = [];
        lastVisible = null;
        pagestatus = 0;
        userproductsList.innerHTML = "";

        // Render filtered products
        await renderPoductLists();
        console.log("Filters Applied:", FILTERSQUERY);

    } catch (error) {
        console.error("Error applying filters:", error);
    }
}


// 🔄 Reset Filters
async function ResetFilter() {
    try {
        // Reset filter object
        FILTERSQUERY = {
            district: "",
            tahsil: "",
            village: "",
            category: "",
        };

        // Reset Firestore query to full collection
        QUERY_PRODUCTS = firebase.firestore().collection("ECommerce");

        // Reset pagination + UI
        temp_documents = [];
        orginal_documents = [];
        pageSnapshots = [];
        lastVisible = null;
        pagestatus = 0;
        userproductsList.innerHTML = "";

        // Hide reset button
        document.getElementById("ResetFilterInModal").classList.add("d-none");

        // Reset dropdown labels
        const dropdownDefaults = {
            "dropdown-filter-vibhag": "विभाग",
            "dropdown-filter-jilla": "जिल्हा",
            "dropdown-filter-thaluka": "तालुका",
            "dropdown-filter-gaav": "गाव",
            "dropdown-filter-category": "Category"
        };

        Object.entries(dropdownDefaults).forEach(([id, text]) => {
            const el = document.getElementById(id);
            if (el) el.textContent = text;
        });

        // Render all products again
        await renderPoductLists();
        console.log("Filters Reset");

    } catch (error) {
        console.error("Error resetting filters:", error);
    }
}
