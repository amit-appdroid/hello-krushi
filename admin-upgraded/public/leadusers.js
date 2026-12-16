
var renderleadusers = document.getElementById('renderleadusers');

document.getElementById('leaduserscollection').classList.add('d-none');
document.getElementById('showNoDataFound').classList.add('d-flex');
document.getElementById('showNoDataFound').classList.remove('d-none');


var pageStatus = 0;
var paginationIndex = 0;
var tempData = [];
var orginalData = [];
var srNo = 0;
var QUERYLEAD = firebase.firestore().collection('LeadUsers').orderBy('date', 'desc');

function renderLeadusers() {
    pageStatus = 0;
    paginationIndex = 0;
    tempData = [];
    orginalData = [];
    srNo = 0;

    QUERYLEAD = firebase.firestore().collection('LeadUsers').orderBy('date', 'desc');

    QUERYLEAD.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        $("#renderleadusers").html('');
        querySnapshot.forEach((doc) => {
            tempData.push({
                docid: doc.id,
                serno: srNo + 1,
                regdate: moment(doc.data().date.toDate()).format("DD/MM/YYYY"),
                ...doc.data()
            })
        })
    }).then(() => {
        if (tempData.length > 0) {
            orginalData[pageStatus] = tempData;
            console.log(orginalData);
            renderLeadUserTabluar(orginalData, pageStatus);
            document.getElementById('leaduserscollection').classList.remove('d-none');
            document.getElementById('showNoDataFound').classList.remove('d-flex');
            document.getElementById('showNoDataFound').classList.add('d-none');
        } else {
            document.getElementById('leaduserscollection').classList.add('d-none');
            document.getElementById('showNoDataFound').classList.add('d-flex');
            document.getElementById('showNoDataFound').classList.remove('d-none');
        }
    })
};
renderLeadusers();


function renderLeadUserTabluar(orginalData, pagestatus) {

    orginalData[pagestatus].forEach((data) => {
        $("#renderleadusers").append(`
            <tr id="parent-${data.docid}" >
                <td>${data.regdate}</td>
                <td>${data.userName}</td>
                <td style="cursor: pointer;" onclick="clickToOpenLeadUsers('${data.ownerId}')" >${data.shopId?.replace(/_/g, ' ').replace(/\b\w/g, c => c.toUpperCase()) || ''}</td>
                <td>${data.userContact}</td>
                <td>${data.productName}</td>
                <td>
                    <button type="button" class="btn btn-sm shadow-none rounded-0 btn-danger float-right mr-2" id="${data.docid}" onclick="DeleteShop('${data.docid}')">
                        <i class="fas fa-trash-alt"></i>
                    </button>
                </td>
            </tr>
        `);
    })

}


function DeleteShop(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("LeadUsers").doc(id).delete().then(function () {

            document.getElementById(`parent-${id}`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}


var PrevBt = document.getElementById('PrevBt');
var NextBt = document.getElementById('NextBt');

function nextPage() {
    tempData = [];
    tempIndex = 0;
    if (pageStatus === paginationIndex) {
        paginationIndex++;
        pageStatus++;
        QUERYLEAD.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available");
                    return;
                }
                else {
                    $("#renderleadusers").html('');
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempData.push({
                            docid: doc.id,
                            serno: srNo + 1,
                            regdate: moment(doc.data().date.toDate()).format("DD/MM/YYYY"),
                            ...doc.data()
                        })
                    })
                    orginalData[pageStatus] = tempData;
                    console.log(orginalData);
                    renderLeadUserTabluar(orginalData, pageStatus);
                }
            });
    }
    else {
        if (orginalData.length - 1 !== pageStatus) {
            $("#renderleadusers").html('');
            renderLeadUserTabluar(orginalData, pageStatus + 1);
            pageStatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(orginalData)
        console.log(`pageStatus : ${pageStatus} , paginationIndex : ${paginationIndex}`)
    }
    PrevBt.disabled = false;

}

function previousPage() {
    NextBt.disabled = false;
    if (pageStatus > 0) {
        $("#renderleadusers").html('');
        pageStatus--;
        renderLeadUserTabluar(orginalData, pageStatus);
        if (orginalData.length === 1 && pageStatus === 0) {

            NextBt.disabled = true;
        } else {

            NextBt.disabled = false;
        }
    }
    if (pageStatus === 0) {
        PrevBt.disabled = true;
    }
}


var userdoc = localStorage.getItem('userDocId');
var userId = localStorage.getItem('UserId');

function clickToOpenLeadUsers(id) {
    console.log(id);
    localStorage.setItem('UserId', id);
    localStorage.removeItem('userDocId');
    window.location.href = './lead-users.html';
}




document.addEventListener("DOMContentLoaded", async () => {
    const docRef = await firebase.firestore().collection("Shops").orderBy("shopName");
    const refSnap = await docRef.get();
    const shopids = refSnap.docs.map((doc) => { return doc.id });
    console.log(shopids);

    const shopsdata = []
    shopids.forEach((data) => {
        shopsdata.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
    })
    $('#menuitemshops').html(shopsdata.join(""))
    $('#menuitemshops').on('click', '.dropdown-item', async function (e) {
        document.getElementById('shopids').innerText = `${e.target.value}`;
        $("#shopids").dropdown('toggle');
        await changeContent(e.target.value);
    })
    $('#searchshops').on('input', function (e) {
        const searchTerm = e.target.value.toLowerCase();
        const filteredUserTypes = shopids.filter((type) =>
            type.toLowerCase().includes(searchTerm)
        );
        const filteredContents = filteredUserTypes.map(
            (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
        );
        $('#menuitemshops').html(filteredContents.join(''));
    });
})


document.getElementById("resetFilters").addEventListener("click", ResetFilterSearch);
function ResetFilterSearch() {
    QUERYLEAD = firebase.firestore().collection('LeadUsers').orderBy('date', 'desc');
    document.getElementById('shopids').innerText = "Shops";
    const countElement = document.getElementById("countagents");
    countElement.innerHTML = `COUNTS : 0`;
    countElement.classList.add("d-none"); // hide if count is 0
    document.getElementById("resetFilters").classList.add("d-none");
    renderLeadusers();
}


async function changeContent(shopid) {
    // Reset variables
    pageStatus = 0;
    paginationIndex = 0;
    tempData = [];
    orginalData = [];
    srNo = 0;

    QUERYLEAD = firebase.firestore()
        .collection('LeadUsers')
        .where('shopId', '==', shopid)
        .orderBy('date', 'desc');

    try {
        // Get document count
        const snapSize = await QUERYLEAD.get();
        const count = snapSize.size;
        const countElement = document.getElementById("countagents");
        countElement.innerHTML = `COUNTS : ${count}`;
        countElement.classList.toggle("d-none", count === 0); // hide if count is 0
        document.getElementById("resetFilters").classList.remove("d-none");
        // Fetch paginated data
        const querySnapshot = await QUERYLEAD.limit(5).get();
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];

        // Clear previous content
        $("#renderleadusers").html('');

        // Push formatted data
        querySnapshot.forEach((doc, index) => {
            tempData.push({
                docid: doc.id,
                serno: srNo + index + 1,
                regdate: moment(doc.data().date.toDate()).format("DD/MM/YYYY"),
                ...doc.data()
            });
        });

        if (tempData.length > 0) {
            orginalData[pageStatus] = tempData;
            renderLeadUserTabluar(orginalData, pageStatus);

            document.getElementById('leaduserscollection').classList.remove('d-none');
            document.getElementById('showNoDataFound').classList.add('d-none');
            document.getElementById('showNoDataFound').classList.remove('d-flex');
        } else {
            document.getElementById('leaduserscollection').classList.add('d-none');
            document.getElementById('showNoDataFound').classList.remove('d-none');
            document.getElementById('showNoDataFound').classList.add('d-flex');
        }

    } catch (error) {
        console.error("Error loading lead users:", error);
        alert("Failed to load data.");
    } finally {

    }
}
