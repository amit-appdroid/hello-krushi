var NoProduct = document.getElementById("NoProduct");
var userproductsList = document.getElementById("userproductsList");
var LoadMoreButton = document.getElementById("LoadMoreButton");

var temp_documents = [];
var orginal_documents = [];
var pageSnapshots = [];
var lastVisible = null;
var pagestatus = 0;
var pageSize = 4;
var QUERY_PRODUCTS = firebase.firestore().collection("ECommerce").orderBy("date", "desc");

async function renderPoductLists(direction) {
    // Show loader and hide content while fetching
    NoProduct.classList.remove("d-none");
    userproductsList.classList.add("d-none");
    LoadMoreButton.classList.add("d-none");

    if (direction === "next") pagestatus++;

    try {
        // ✅ 1️⃣ Use cached page if already fetched
        if (temp_documents[pagestatus]) {
            fetchRecors(temp_documents[pagestatus]);
            updatePaginationButtons();
            return;
        }

        // ✅ 2️⃣ Base query
        let QUERY_PRODUCTS = firebase.firestore()
            .collection("ECommerce")
            .orderBy("date", "desc")
            .limit(pageSize);

        // ✅ 3️⃣ Add pagination cursor if not on first page
        if (pagestatus > 0 && pageSnapshots[pagestatus - 1]) {
            QUERY_PRODUCTS = QUERY_PRODUCTS.startAfter(pageSnapshots[pagestatus - 1]);
        }

        // ✅ 4️⃣ Fetch product documents
        const snap = await QUERY_PRODUCTS.get();
        LoadMoreButton.disabled = false;

        if (snap.empty) {
            NoProduct.classList.remove("d-none");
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

        // ✅ 7️⃣ Render products
        fetchRecors(docs);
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


function updatePaginationButtons() {
    LoadMoreButton.disabled = temp_documents[pagestatus]?.length < pageSize;
}

function fetchRecors(documents) {
    console.log(documents)
    userproductsList.innerHTML = "";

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

        console.log(userInfo.userName)
        // const DATE = moment(date.toDate()).format("LL");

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
  <div id="${documentid}" class="col-12 col-sm-6 col-md-6 col-lg-4 mb-3">
    <div class="card shadow-sm border-0 h-100">
      
      <!-- Image Section -->
      <div class="position-relative card-img-container">
        <img src="${image}" class="card-img rounded-0" alt="${title}" />

        <!-- Profile + Title -->
        <div class="profile-title">
          <img src="${profile_pic || '../img/person.svg'}" 
               class="rounded-circle border border-light me-2 profile-img" 
               alt="Profile" />
          <div class="title">${contactPersonName}</div>
        </div>

        <!-- Category Badge -->
        <div class="category-badge">
          <span class="badge bg-danger text-white rounded-2 shadow px-3 py-2">
            ${category}
          </span>
        </div>
      </div>

      <!-- Card Body -->
      <div class="card-body">
        <div class="info-list">
          <div class="info-row"><strong>District:</strong><span>${district}</span></div>
          <div class="info-row"><strong>Taluka:</strong><span>${tahsil}</span></div>
          <div class="info-row"><strong>Village:</strong><span>${village}</span></div>
        </div>
      </div>
      <div class="card-footer bg-transparent border-0 d-flex justify-content-between">
    <button 
        class="btn btn-info btn-icon-split btn-sm"
        id="${documentid}"
        onclick="openProductInfo(this.id, '${profile_pic}', '${userInfo.userName}', '${userInfo.userContact}')">
        <span class="icon text-white-50">
            <i class="fas fa-info-circle"></i>
        </span>
        <span class="text text-white">View</span>
    </button>

    <button 
        class="btn btn-danger btn-icon-split btn-sm"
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
}




document.addEventListener("DOMContentLoaded", async () => {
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

function openProductInfo(id, profilepic, username, usercontact) {
    console.log(id, profilepic, username, usercontact)
    $('#viewProductModelPost').modal("show");
    ResetModal();
}



function ResetModal() {
    document.getElementById("saveButton").style.display = "none";
    document.getElementById("Edit_Vibhag_div").style.display = "none"
    document.getElementById("Edit_district_div").style.display = "none"
    document.getElementById("Edit_Taluka_div").style.display = "none"
    document.getElementById("Edit_Gav_div").style.display = "none"


    document.getElementById("Product_District_div").style.display = ""
    document.getElementById("Product_Taluka_div").style.display = ""
    document.getElementById("Product_Village_div").style.display = ""
    document.getElementById("product-Category").style.display = ""
    document.getElementById("E_product-Category").style.display = "none"
    document.getElementById("product-discription").style.display = ""
    document.getElementById("product-discription_E").style.display = "none"
    document.getElementById("Product_Qty").style.display = "flex"
    document.getElementById("product-Qty_Edit_Div").style.display = "none"
    document.getElementById("product-price").style.display = ""
    document.getElementById("product-price_Edits").style.display = "none"
    document.getElementById("discount-price").style.display = ""
    document.getElementById("discount-price_Edits").style.display = "none"
    document.getElementById("discount-in-percent").style.display = ""
    document.getElementById("discount-in-percent_Edits").style.display = "none"
    document.getElementById("product-post-img").style.display = ""
    document.getElementById("product-post-img_edit").style.display = "none"
}